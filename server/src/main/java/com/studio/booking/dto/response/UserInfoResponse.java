package com.studio.booking.dto.response;

import com.studio.booking.enums.RoleEnum;
import com.studio.booking.enums.MemberLevelEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户信息响应DTO
 */
@Data
public class UserInfoResponse {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 角色
     */
    private RoleEnum role;

    /**
     * 会员等级
     */
    private MemberLevelEnum memberLevel;

    /**
     * 账户余额
     */
    private BigDecimal balance;

    /**
     * 积分
     */
    private Integer points;

    /**
     * 邀请码
     */
    private String referralCode;

    /**
     * 注册时间
     */
    private LocalDateTime createdAt;
}
