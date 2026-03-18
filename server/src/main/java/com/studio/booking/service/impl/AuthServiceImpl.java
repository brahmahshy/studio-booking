package com.studio.booking.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.studio.booking.common.constant.ErrorCode;
import com.studio.booking.common.exception.BusinessException;
import com.studio.booking.common.utils.JwtUtils;
import com.studio.booking.dto.request.LoginRequest;
import com.studio.booking.dto.request.RegisterRequest;
import com.studio.booking.dto.response.LoginResponse;
import com.studio.booking.dto.response.UserInfoResponse;
import com.studio.booking.entity.User;
import com.studio.booking.enums.RoleEnum;
import com.studio.booking.enums.MemberLevelEnum;
import com.studio.booking.mapper.UserMapper;
import com.studio.booking.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String VERIFY_CODE_KEY = "verify_code:";
    private static final long VERIFY_CODE_EXPIRE = 5 * 60; // 5分钟

    @Override
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getPhone, request.getAccount())
        );

        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        // 验证密码
        if (!BCrypt.checkpw(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR, "密码错误");
        }

        // 检查是否黑名单
        if (user.getIsBlacklisted()) {
            throw new BusinessException(ErrorCode.USER_IS_BLACKLISTED, "账号已被禁用");
        }

        // 生成Token
        return generateLoginResponse(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        // 验证两次密码
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "两次密码输入不一致");
        }

        // 验证验证码
        String codeKey = VERIFY_CODE_KEY + request.getPhone();
        String savedCode = (String) redisTemplate.opsForValue().get(codeKey);
        if (savedCode == null || !savedCode.equals(request.getCode())) {
            throw new BusinessException(ErrorCode.VERIFY_CODE_ERROR, "验证码错误或已过期");
        }

        // 检查手机号是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, request.getPhone());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ErrorCode.USER_PHONE_EXISTS, "手机号已被注册");
        }

        // 生成邀请码
        String referralCode = generateReferralCode();

        // 查找邀请人
        Long referrerId = null;
        if (StrUtil.isNotBlank(request.getReferralCode())) {
            User referrer = userMapper.selectOne(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getReferralCode, request.getReferralCode())
            );
            if (referrer != null) {
                referrerId = referrer.getId();
            }
        }

        // 创建用户
        User user = new User();
        user.setPhone(request.getPhone());
        user.setPassword(BCrypt.hashpw(request.getPassword()));
        user.setNickname("用户" + RandomUtil.randomNumbers(6));
        user.setRole(RoleEnum.USER);
        user.setMemberLevel(MemberLevelEnum.NORMAL);
        user.setBalance(BigDecimal.ZERO);
        user.setPoints(0);
        user.setIsBlacklisted(false);
        user.setReferralCode(referralCode);
        user.setReferrerId(referrerId);

        userMapper.insert(user);

        // 删除验证码
        redisTemplate.delete(codeKey);

        log.info("新用户注册: phone={}, referralCode={}", request.getPhone(), referralCode);
    }

    @Override
    public LoginResponse wechatLogin(String code) {
        // TODO: 调用微信API获取openid
        // 这里简化处理，实际需要调用微信接口
        String openid = "mock_" + code;

        // 查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getOpenid, openid)
        );

        // 如果不存在，创建新用户
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname("微信用户" + RandomUtil.randomNumbers(6));
            user.setRole(RoleEnum.USER);
            user.setMemberLevel(MemberLevelEnum.NORMAL);
            user.setBalance(BigDecimal.ZERO);
            user.setPoints(0);
            user.setIsBlacklisted(false);
            user.setReferralCode(generateReferralCode());
            userMapper.insert(user);
        }

        // 检查是否黑名单
        if (user.getIsBlacklisted()) {
            throw new BusinessException(ErrorCode.USER_IS_BLACKLISTED, "账号已被禁用");
        }

        return generateLoginResponse(user);
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        // 验证refreshToken
        if (!jwtUtils.validateToken(refreshToken)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Token已过期");
        }

        Long userId = jwtUtils.getUserId(refreshToken);
        User user = userMapper.selectById(userId);

        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        return generateLoginResponse(user);
    }

    @Override
    public void sendVerifyCode(String phone) {
        // 检查发送频率
        String rateKey = "verify_code_rate:" + phone;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(rateKey))) {
            throw new BusinessException(ErrorCode.VERIFY_CODE_SEND_TOO_FREQUENT, "发送太频繁，请稍后再试");
        }

        // 生成验证码
        String code = RandomUtil.randomNumbers(6);

        // 存储验证码
        String codeKey = VERIFY_CODE_KEY + phone;
        redisTemplate.opsForValue().set(codeKey, code, VERIFY_CODE_EXPIRE, TimeUnit.SECONDS);

        // 设置发送频率限制
        redisTemplate.opsForValue().set(rateKey, "1", 60, TimeUnit.SECONDS);

        // TODO: 调用短信服务发送验证码
        log.info("发送验证码: phone={}, code={}", phone, code);
    }

    @Override
    public boolean verifyCode(String phone, String code) {
        String codeKey = VERIFY_CODE_KEY + phone;
        String savedCode = (String) redisTemplate.opsForValue().get(codeKey);
        return savedCode != null && savedCode.equals(code);
    }

    /**
     * 生成登录响应
     */
    private LoginResponse generateLoginResponse(User user) {
        LoginResponse response = new LoginResponse();
        response.setAccessToken(jwtUtils.generateToken(user.getId(), user.getNickname(), user.getRole().getCode()));
        response.setRefreshToken(jwtUtils.generateRefreshToken(user.getId()));
        response.setExpiresIn(7200L);
        response.setUserId(user.getId());
        response.setUsername(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole().getCode());
        return response;
    }

    /**
     * 生成邀请码
     */
    private String generateReferralCode() {
        return "S" + RandomUtil.randomNumbers(7);
    }
}
