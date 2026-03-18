package com.studio.booking.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 场景详情响应DTO
 */
@Data
public class StudioDetailResponse {

    /**
     * 场景ID
     */
    private Long id;

    /**
     * 场景名称
     */
    private String name;

    /**
     * 分类
     */
    private String category;

    /**
     * 描述
     */
    private String description;

    /**
     * 图片列表
     */
    private List<String> images;

    /**
     * 视频URL
     */
    private String video;

    /**
     * 每小时价格
     */
    private BigDecimal priceHour;

    /**
     * 每天价格
     */
    private BigDecimal priceDay;

    /**
     * 容纳人数
     */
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
     * 设备列表
     */
    private List<String> equipment;

    /**
     * 状态
     */
    private Boolean status;

    /**
     * 评分
     */
    private Double rating;

    /**
     * 评价数量
     */
    private Integer reviewCount;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
