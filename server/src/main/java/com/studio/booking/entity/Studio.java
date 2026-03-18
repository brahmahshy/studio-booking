package com.studio.booking.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 场景实体
 */
@Data
@TableName("studio")
public class Studio implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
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
