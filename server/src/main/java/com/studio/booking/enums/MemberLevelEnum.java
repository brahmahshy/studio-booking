package com.studio.booking.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 会员等级枚举
 */
@Getter
@AllArgsConstructor
public enum MemberLevelEnum {

    NORMAL(0, "普通会员"),
    SILVER(1, "银卡会员"),
    GOLD(2, "金卡会员"),
    BLACK(3, "黑卡会员");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;
}
