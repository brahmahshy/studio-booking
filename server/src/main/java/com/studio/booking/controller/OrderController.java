package com.studio.booking.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studio.booking.common.annotation.IgnoreAuth;
import com.studio.booking.common.result.Result;
import com.studio.booking.entity.Order;
import com.studio.booking.service.OrderService;
import com.studio.booking.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 */
@Tag(name = "订单管理")
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    @Operation(summary = "创建订单")
    @PostMapping
    public Result<Order> createOrder(
            @RequestParam Long bookingId,
            @RequestParam(required = false) Long couponId) {
        // TODO: 计算订单金额（需要结合场景价格和预约时段）
        // 暂时模拟金额
        Long userId = userService.getCurrentUserId();
        return Result.success(orderService.createOrder(userId, bookingId, new java.math.BigDecimal("168.00"), couponId));
    }

    @Operation(summary = "获取我的订单列表")
    @GetMapping
    public Result<IPage<Order>> getMyOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer paymentStatus) {
        Long userId = userService.getCurrentUserId();
        Page<Order> page = new Page<>(pageNum, pageSize);
        return Result.success(orderService.getUserOrders(userId, page, paymentStatus));
    }

    @Operation(summary = "获取订单详情")
    @GetMapping("/{id}")
    public Result<Order> getOrderDetail(@PathVariable Long id) {
        return Result.success(orderService.getOrderDetail(id));
    }

    @Operation(summary = "支付订单")
    @PostMapping("/{id}/pay")
    public Result<Void> payOrder(@PathVariable Long id, @RequestParam String paymentMethod) {
        orderService.payOrder(id, paymentMethod);
        return Result.success();
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        Long userId = userService.getCurrentUserId();
        orderService.cancelOrder(id, userId);
        return Result.success();
    }

    @Operation(summary = "申请退款")
    @PostMapping("/{id}/refund")
    public Result<Void> applyRefund(@PathVariable Long id) {
        Long userId = userService.getCurrentUserId();
        orderService.applyRefund(id, userId);
        return Result.success();
    }
}
