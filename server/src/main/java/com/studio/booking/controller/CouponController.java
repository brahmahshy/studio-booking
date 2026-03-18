package com.studio.booking.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studio.booking.common.annotation.IgnoreAuth;
import com.studio.booking.common.result.Result;
import com.studio.booking.entity.Coupon;
import com.studio.booking.entity.UserCoupon;
import com.studio.booking.service.CouponService;
import com.studio.booking.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 优惠券控制器
 */
@Tag(name = "优惠券管理")
@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;
    private final UserService userService;

    @Operation(summary = "获取优惠券列表（可领取）")
    @IgnoreAuth
    @GetMapping("/available")
    public Result<List<Coupon>> getAvailableCoupons() {
        return Result.success(couponService.getAvailableCoupons());
    }

    @Operation(summary = "领取优惠券")
    @PostMapping("/{id}/claim")
    public Result<Void> claimCoupon(@PathVariable Long id) {
        Long userId = userService.getCurrentUserId();
        couponService.claimCoupon(userId, id);
        return Result.success();
    }

    @Operation(summary = "获取我的优惠券")
    @GetMapping("/my")
    public Result<IPage<UserCoupon>> getMyCoupons(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Long userId = userService.getCurrentUserId();
        Page<UserCoupon> page = new Page<>(pageNum, pageSize);
        return Result.success(couponService.getUserCoupons(userId, page, status));
    }

    @Operation(summary = "使用优惠券")
    @PostMapping("/use")
    public Result<Void> useCoupon(@RequestParam Long couponId) {
        Long userId = userService.getCurrentUserId();
        couponService.useCoupon(userId, couponId);
        return Result.success();
    }
}
