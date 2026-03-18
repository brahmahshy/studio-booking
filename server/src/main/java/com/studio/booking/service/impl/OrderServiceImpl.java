package com.studio.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studio.booking.common.constant.ErrorCode;
import com.studio.booking.common.exception.BusinessException;
import com.studio.booking.entity.Booking;
import com.studio.booking.entity.Order;
import com.studio.booking.entity.User;
import com.studio.booking.enums.PaymentStatusEnum;
import com.studio.booking.enums.RefundStatusEnum;
import com.studio.booking.mapper.OrderMapper;
import com.studio.booking.service.BookingService;
import com.studio.booking.service.OrderService;
import com.studio.booking.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final BookingService bookingService;
    private final UserService userService;

    @Value("${payment.deposit-mode:false}")
    private boolean depositMode;

    @Value("${payment.deposit-ratio:0.3}")
    private BigDecimal depositRatio;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(Long userId, Long bookingId, BigDecimal amount, Long couponId) {
        // 校验预约
        Booking booking = bookingService.getById(bookingId);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND, "预约不存在");
        }
        if (!booking.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权为此预约创建订单");
        }

        // 检查是否已有订单
        long count = count(new LambdaQueryWrapper<Order>()
                .eq(Order::getBookingId, bookingId)
        );
        if (count > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "该预约已存在订单");
        }

        // 计算金额（根据配置决定是全款还是定金）
        BigDecimal orderAmount = amount;
        BigDecimal depositAmount = null;
        if (depositMode) {
            depositAmount = amount.multiply(depositRatio).setScale(2, BigDecimal.ROUND_HALF_UP);
            orderAmount = depositAmount;
        }

        // 创建订单
        Order order = new Order();
        order.setBookingId(bookingId);
        order.setUserId(userId);
        order.setAmount(amount);
        order.setDepositAmount(depositAmount);
        order.setPaymentStatus(PaymentStatusEnum.PENDING);
        order.setRefundStatus(RefundStatusEnum.NONE);

        save(order);

        log.info("创建订单: orderId={}, userId={}, bookingId={}, amount={}",
                order.getId(), userId, bookingId, orderAmount);

        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long orderId, String paymentMethod) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        if (order.getPaymentStatus() != PaymentStatusEnum.PENDING) {
            throw new BusinessException(ErrorCode.ORDER_ALREADY_PAID, "订单已支付");
        }

        // TODO: 调用微信支付API

        // 更新订单状态
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus(PaymentStatusEnum.PAID);
        order.setPaymentTime(LocalDateTime.now());
        // 生成微信订单号（实际应为微信返回）
        order.setTradeNo("WX" + System.currentTimeMillis());

        updateById(order);

        log.info("订单支付成功: orderId={}, tradeNo={}", orderId, order.getTradeNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权取消此订单");
        }
        if (order.getPaymentStatus() == PaymentStatusEnum.PAID) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "已支付订单无法取消，请申请退款");
        }

        // 删除订单（逻辑删除）
        removeById(orderId);

        // 更新预约状态为取消
        if (order.getBookingId() != null) {
            bookingService.cancelBooking(order.getBookingId(), userId);
        }

        log.info("取消订单: orderId={}, userId={}", orderId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyRefund(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权申请退款");
        }
        if (order.getPaymentStatus() != PaymentStatusEnum.PAID) {
            throw new BusinessException(ErrorCode.ORDER_NOT_PAID, "订单未支付，无法退款");
        }
        if (order.getRefundStatus() == RefundStatusEnum.APPLYING) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "退款申请处理中");
        }

        // 更新退款状态
        order.setRefundStatus(RefundStatusEnum.APPLYING);
        updateById(order);

        log.info("申请退款: orderId={}, userId={}", orderId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processRefund(Long orderId, boolean approved) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        if (order.getRefundStatus() != RefundStatusEnum.APPLYING) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "退款申请状态异常");
        }

        if (approved) {
            // TODO: 调用微信退款API

            // 更新订单状态
            order.setRefundStatus(RefundStatusEnum.PROCESSED);
            order.setRefundAmount(order.getAmount());
            order.setRefundTime(LocalDateTime.now());
            order.setPaymentStatus(PaymentStatusEnum.REFUNDED);

            // 退回用户余额（如果是余额支付）
            // 实际应根据paymentMethod判断

            // 更新用户积分（如果已发放）
            // 扣减积分逻辑

            log.info("退款处理-通过: orderId={}", orderId);
        } else {
            // 拒绝退款
            order.setRefundStatus(RefundStatusEnum.REJECTED);
            log.info("退款处理-拒绝: orderId={}", orderId);
        }

        updateById(order);
    }

    @Override
    public IPage<Order> getUserOrders(Long userId, Page<Order> page, Integer paymentStatus) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreatedAt);

        if (paymentStatus != null) {
            wrapper.eq(Order::getPaymentStatus, paymentStatus);
        }

        return page(page, wrapper);
    }

    @Override
    public Order getOrderDetail(Long id) {
        Order order = getById(id);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        return order;
    }
}
