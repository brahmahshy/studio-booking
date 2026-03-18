package com.studio.booking.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studio.booking.common.exception.BusinessException;
import com.studio.booking.dto.response.UserInfoResponse;
import com.studio.booking.entity.User;
import com.studio.booking.enums.RoleEnum;
import com.studio.booking.mapper.UserMapper;
import com.studio.booking.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    // TODO: 从ThreadLocal或JWT中获取当前用户ID
    private static final Long MOCK_CURRENT_USER_ID = 1L;

    @Override
    public Long getCurrentUserId() {
        // TODO: 实际应从JWT或ThreadLocal中获取
        return MOCK_CURRENT_USER_ID;
    }

    @Override
    public User getCurrentUser() {
        Long userId = getCurrentUserId();
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(2001, "用户不存在");
        }
        return user;
    }

    @Override
    public UserInfoResponse getCurrentUserInfo() {
        User user = getCurrentUser();
        UserInfoResponse response = new UserInfoResponse();
        response.setId(user.getId());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole());
        response.setMemberLevel(user.getMemberLevel());
        response.setBalance(user.getBalance());
        response.setPoints(user.getPoints());
        response.setReferralCode(user.getReferralCode());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }

    @Override
    public void updateUserInfo(UserInfoResponse request) {
        User user = getCurrentUser();

        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }

        updateById(user);
        log.info("更新用户信息: userId={}", user.getId());
    }

    @Override
    public void applyAsPhotographer() {
        User user = getCurrentUser();

        if (user.getRole() == RoleEnum.PHOTOGRAPHER) {
            throw new BusinessException(2003, "您已经是认证摄影师");
        }

        // TODO: 实际应创建摄影师认证申请记录
        user.setRole(RoleEnum.PHOTOGRAPHER);
        updateById(user);

        log.info("用户申请成为摄影师: userId={}", user.getId());
    }
}
