package com.studio.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studio.booking.common.constant.ErrorCode;
import com.studio.booking.common.exception.BusinessException;
import com.studio.booking.entity.Coupon;
import com.studio.booking.entity.UserCoupon;
import com.studio.booking.mapper.CouponMapper;
import com.studio.booking.mapper.UserCouponMapper;
import com.studio.booking.service.CouponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠券服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {

    private final UserCouponMapper userCouponMapper;

    @Override
    public List<Coupon> getAvailableCoupons() {
        LocalDateTime now = LocalDateTime.now();
        return list(new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getStatus, true)
                .le(Coupon::getValidFrom, now)
                .ge(Coupon::getValidTo, now)
                .apply("total_count > used_count")
                .orderByAsc(Coupon::getCreatedAt)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claimCoupon(Long userId, Long couponId) {
        Coupon coupon = getById(couponId);
        if (coupon == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "优惠券不存在");
        }

        // 检查是否在有效期内
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidTo())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "优惠券不在有效期内");
        }

        // 检查是否还有库存
        if (coupon.getUsedCount() >= coupon.getTotalCount()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "优惠券已领完");
        }

        // 检查用户是否已领取
        long count = userCouponMapper.selectCount(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getCouponId, couponId)
        );
        if (count > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "您已领取过该优惠券");
        }

        // 领取优惠券
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0); // 未使用
        userCouponMapper.insert(userCoupon);

        // 更新已使用数量
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        updateById(coupon);

        log.info("用户领取优惠券: userId={}, couponId={}", userId, couponId);
    }

    @Override
    public IPage<UserCoupon> getUserCoupons(Long userId, Page<UserCoupon> page, Integer status) {
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId);

        if (status != null) {
            wrapper.eq(UserCoupon::getStatus, status);
        }

        return userCouponMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void useCoupon(Long userId, Long couponId) {
        UserCoupon userCoupon = userCouponMapper.selectById(couponId);
        if (userCoupon == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "优惠券不存在");
        }
        if (!userCoupon.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权使用此优惠券");
        }
        if (userCoupon.getStatus() != 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "优惠券不可用");
        }

        // 检查优惠券是否在有效期内
        Coupon coupon = getById(userCoupon.getCouponId());
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(coupon.getValidTo())) {
            userCoupon.setStatus(2); // 已过期
        } else {
            userCoupon.setStatus(1); // 已使用
            userCoupon.setUsedTime(now);
        }
        userCouponMapper.updateById(userCoupon);

        log.info("使用优惠券: userId={}, couponId={}", userId, couponId);
    }

    @Override
    public BigDecimal calculateDiscount(Long couponId, BigDecimal orderAmount) {
        Coupon coupon = getById(couponId);
        if (coupon == null) {
            return BigDecimal.ZERO;
        }

        // 检查最低消费
        if (orderAmount.compareTo(coupon.getMinAmount()) < 0) {
            return BigDecimal.ZERO;
        }

        // 计算优惠
        if (coupon.getType() == 1) {
            // 满减
            return coupon.getValue();
        } else if (coupon.getType() == 2) {
            // 折扣
            return orderAmount.subtract(orderAmount.multiply(coupon.getValue()));
        }

        return BigDecimal.ZERO;
    }
}
