package com.studio.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studio.booking.common.constant.ErrorCode;
import com.studio.booking.common.exception.BusinessException;
import com.studio.booking.entity.AffiliateRecord;
import com.studio.booking.entity.Order;
import com.studio.booking.entity.User;
import com.studio.booking.enums.PaymentStatusEnum;
import com.studio.booking.mapper.AffiliateRecordMapper;
import com.studio.booking.service.AffiliateService;
import com.studio.booking.service.OrderService;
import com.studio.booking.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分销服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AffiliateServiceImpl extends ServiceImpl<AffiliateRecordMapper, AffiliateRecord> implements AffiliateService {

    private final UserService userService;
    private final OrderService orderService;

    @Value("${storage.prefix:https://your-domain.com}")
    private String domain;

    @Value("${affiliate.default-rate:0.1}")
    private BigDecimal defaultRate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindReferrer(Long userId, String referralCode) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        // 检查是否已有上级
        if (user.getReferrerId() != null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "您已绑定邀请关系，无法修改");
        }

        // 查找邀请人
        User referrer = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getReferralCode, referralCode)
        );

        if (referrer == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "邀请码无效");
        }

        if (referrer.getId().equals(userId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "不能邀请自己");
        }

        // 绑定关系
        user.setReferrerId(referrer.getId());
        userService.updateById(user);

        log.info("绑定分销关系: userId={}, referrerId={}", userId, referrer.getId());
    }

    @Override
    public Map<String, Object> getAffiliateStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        // 累计推广用户数
        long totalUsers = userService.count(new LambdaQueryWrapper<User>()
                .eq(User::getReferrerId, userId)
        );

        // 累计订单数
        long totalOrders = count(new LambdaQueryWrapper<AffiliateRecord>()
                .eq(AffiliateRecord::getUserId, userId)
        );

        // 查询累计佣金
        List<AffiliateRecord> records = list(new LambdaQueryWrapper<AffiliateRecord>()
                .eq(AffiliateRecord::getUserId, userId)
                .ge(AffiliateRecord::getStatus, 1)
        );
        
        BigDecimal totalCommission = BigDecimal.ZERO;
        BigDecimal availableCommission = BigDecimal.ZERO;
        
        for (AffiliateRecord record : records) {
            totalCommission = totalCommission.add(record.getCommission());
            if (record.getStatus() == 1) {
                availableCommission = availableCommission.add(record.getCommission());
            }
        }

        stats.put("totalUsers", totalUsers);
        stats.put("totalOrders", totalOrders);
        stats.put("totalCommission", totalCommission);
        stats.put("availableCommission", availableCommission);

        return stats;
    }

    @Override
    public IPage<AffiliateRecord> getAffiliateRecords(Long userId, Page<AffiliateRecord> page) {
        return page(page, new LambdaQueryWrapper<AffiliateRecord>()
                .eq(AffiliateRecord::getUserId, userId)
                .orderByDesc(AffiliateRecord::getCreatedAt)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyWithdraw(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "提现金额必须大于0");
        }

        // 检查可提现金额
        Map<String, Object> stats = getAffiliateStats(userId);
        BigDecimal available = (BigDecimal) stats.get("availableCommission");

        if (amount.compareTo(available) > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "可提现余额不足");
        }

        // 检查最低提现金额
        if (amount.compareTo(new BigDecimal("10")) < 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "最低提现金额为10元");
        }

        // TODO: 创建提现记录，实际转账需要对接微信企业付款

        log.info("用户申请提现: userId={}, amount={}", userId, amount);
    }

    @Override
    public String getPromotionLink(Long userId) {
        User user = userService.getById(userId);
        if (user == null || user.getReferralCode() == null) {
            return domain + "?ref=" + userId;
        }

        return domain + "?ref=" + user.getReferralCode();
    }

    /**
     * 订单完成后计算分销佣金（由订单服务调用）
     */
    public void settleCommission(Long orderId) {
        Order order = orderService.getById(orderId);
        if (order == null || order.getPaymentStatus() != PaymentStatusEnum.PAID) {
            return;
        }

        User user = userService.getById(order.getUserId());
        if (user == null || user.getReferrerId() == null) {
            return; // 没有上级
        }

        Long referrerId = user.getReferrerId();

        // 计算佣金
        BigDecimal commission = order.getAmount()
                .multiply(defaultRate)
                .setScale(2, RoundingMode.HALF_UP);

        // 创建分销记录
        AffiliateRecord record = new AffiliateRecord();
        record.setUserId(referrerId);
        record.setOrderId(orderId);
        record.setCommission(commission);
        record.setRate(defaultRate);
        record.setStatus(1); // 已结算

        save(record);

        log.info("结算分销佣金: orderId={}, referrerId={}, commission={}",
                orderId, referrerId, commission);
    }
}
