package com.studio.booking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 预约请求DTO
 */
@Data
public class BookingRequest {

    /**
     * 场景ID
     */
    @NotNull(message = "场景ID不能为空")
    private Long studioId;

    /**
     * 预约日期
     */
    @NotBlank(message = "预约日期不能为空")
    private LocalDate bookingDate;

    /**
     * 开始时间
     */
    @NotBlank(message = "开始时间不能为空")
    private String timeStart;

    /**
     * 结束时间
     */
    @NotBlank(message = "结束时间不能为空")
    private String timeEnd;

    /**
     * 拍摄类型
     */
    private String type;

    /**
     * 拍摄人数
     */
    private Integer peopleCount = 1;

    /**
     * 备注
     */
    private String remark;

    /**
     * 优惠券ID（可选）
     */
    private Long couponId;
}
