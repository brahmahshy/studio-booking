package com.studio.booking.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 角色枚举
 */
@Getter
@AllArgsConstructor
public enum RoleEnum {

    USER(0, "用户"),
    PHOTOGRAPHER(1, "摄影师"),
    ADMIN(2, "管理员");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;
}
