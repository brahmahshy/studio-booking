package com.studio.booking.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.studio.booking.enums.BookingStatusEnum;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约实体
 */
@Data
@TableName("booking")
public class Booking implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 场景ID
     */
    private Long studioId;

    /**
     * 预约日期
     */
    private LocalDate bookingDate;

    /**
     * 开始时间(09:00)
     */
    private String timeStart;

    /**
     * 结束时间(11:00)
     */
    private String timeEnd;

    /**
     * 拍摄类型
     */
    private String type;

    /**
     * 拍摄人数
     */
    private Integer peopleCount;

    /**
     * 备注
     */
    private String remark;

    /**
     * 状态:0-待审核,1-已通过,2-已拒绝,3-已完成,4-已取消
     */
    private BookingStatusEnum status;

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
