package com.studio.booking.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.studio.booking.entity.Order;

import java.math.BigDecimal;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {

    /**
     * 创建订单
     */
    Order createOrder(Long userId, Long bookingId, BigDecimal amount, Long couponId);

    /**
     * 支付订单
     */
    void payOrder(Long orderId, String paymentMethod);

    /**
     * 取消订单
     */
    void cancelOrder(Long orderId, Long userId);

    /**
     * 申请退款
     */
    void applyRefund(Long orderId, Long userId);

    /**
     * 处理退款
     */
    void processRefund(Long orderId, boolean approved);

    /**
     * 获取用户订单列表
     */
    IPage<Order> getUserOrders(Long userId, Page<Order> page, Integer paymentStatus);

    /**
     * 获取订单详情
     */
    Order getOrderDetail(Long id);
}
