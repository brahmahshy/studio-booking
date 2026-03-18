package com.studio.booking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 场景请求DTO
 */
@Data
public class StudioRequest {

    /**
     * 场景名称
     */
    @NotBlank(message = "场景名称不能为空")
    private String name;

    /**
     * 分类
     */
    @NotBlank(message = "分类不能为空")
    private String category;

    /**
     * 描述
     */
    private String description;

    /**
     * 图片列表(JSON数组)
     */
    private String images;

    /**
     * 视频URL
     */
    private String video;

    /**
     * 每小时价格
     */
    @NotNull(message = "每小时价格不能为空")
    private BigDecimal priceHour;

    /**
     * 每天价格
     */
    private BigDecimal priceDay;

    /**
     * 容纳人数
     */
    @NotNull(message = "容纳人数不能为空")
    private Integer capacity;

    /**
     * 地址
     */
    private String address;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 营业时间
     */
    private String openTime;

    /**
     * 设备列表(JSON数组)
     */
    private String equipment;

    /**
     * 状态:0-下架,1-上架
     */
    private Boolean status;

    /**
     * 排序
     */
    private Integer sort;
}
