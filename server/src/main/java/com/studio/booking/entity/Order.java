package com.studio.booking.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.studio.booking.enums.PaymentStatusEnum;
import com.studio.booking.enums.RefundStatusEnum;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 */
@Data
@TableName("orders")
public class Order implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 预约ID
     */
    private Long bookingId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 订单金额
     */
    private BigDecimal amount;

    /**
     * 定金金额
     */
    private BigDecimal depositAmount;

    /**
     * 支付方式:WECHAT
     */
    private String paymentMethod;

    /**
     * 支付状态:0-待支付,1-已支付,2-已退款
     */
    private PaymentStatusEnum paymentStatus;

    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;

    /**
     * 退款状态:0-无,1-申请中,2-已处理,3-已拒绝
     */
    private RefundStatusEnum refundStatus;

    /**
     * 退款金额
     */
    private BigDecimal refundAmount;

    /**
     * 退款时间
     */
    private LocalDateTime refundTime;

    /**
     * 微信订单号
     */
    private String tradeNo;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}