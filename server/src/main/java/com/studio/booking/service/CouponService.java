package com.studio.booking.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.studio.booking.entity.Coupon;
import com.studio.booking.entity.UserCoupon;

import java.util.List;

/**
 * 优惠券服务接口
 */
public interface CouponService extends IService<Coupon> {

    /**
     * 获取可领取的优惠券列表
     */
    List<Coupon> getAvailableCoupons();

    /**
     * 领取优惠券
     */
    void claimCoupon(Long userId, Long couponId);

    /**
     * 获取用户优惠券列表
     */
    IPage<UserCoupon> getUserCoupons(Long userId, Page<UserCoupon> page, Integer status);

    /**
     * 使用优惠券
     */
    void useCoupon(Long userId, Long couponId);

    /**
     * 计算优惠金额
     */
    java.math.BigDecimal calculateDiscount(Long couponId, java.math.BigDecimal orderAmount);
}
