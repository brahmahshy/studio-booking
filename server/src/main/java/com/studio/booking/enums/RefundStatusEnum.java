package com.studio.booking.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 退款状态枚举
 */
@Getter
@AllArgsConstructor
public enum RefundStatusEnum {

    NONE(0, "无退款"),
    APPLYING(1, "申请中"),
    PROCESSED(2, "已处理"),
    REJECTED(3, "已拒绝");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;
}
