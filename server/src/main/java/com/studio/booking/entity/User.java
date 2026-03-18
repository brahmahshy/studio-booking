package com.studio.booking.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.studio.booking.enums.MemberLevelEnum;
import com.studio.booking.enums.RoleEnum;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户实体
 */
@Data
@TableName("user")
public class User implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 微信openid
     */
    private String openid;

    /**
     * 微信unionid
     */
    private String unionid;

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
     * 密码(Bcrypt加密)
     */
    private String password;

    /**
     * 角色:0-用户,1-摄影师,2-管理员
     */
    private RoleEnum role;

    /**
     * 会员等级:0-普通,1-银卡,2-金卡,3-黑卡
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
     * 是否黑名单:0-否,1-是
     */
    private Boolean isBlacklisted;

    /**
     * 邀请码
     */
    private String referralCode;

    /**
     * 上级用户ID
     */
    private Long referrerId;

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
