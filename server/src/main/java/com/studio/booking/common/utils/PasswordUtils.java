package com.studio.booking.common.utils;

import cn.hutool.core.util.StrUtil;

import java.util.regex.Pattern;

/**
 * 密码工具类
 */
public class PasswordUtils {

    /**
     * 密码长度范围
     */
    private static final int MIN_LENGTH = 6;
    private static final int MAX_LENGTH = 20;

    /**
     * 验证密码强度
     */
    public static boolean isValidPassword(String password) {
        if (StrUtil.isBlank(password)) {
            return false;
        }
        if (password.length() < MIN_LENGTH || password.length() > MAX_LENGTH) {
            return false;
        }
        // 密码必须是字母和数字的组合
        return Pattern.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,20}$", password);
    }

    /**
     * 验证手机号
     */
    public static boolean isValidPhone(String phone) {
        if (StrUtil.isBlank(phone)) {
            return false;
        }
        return Pattern.matches("^1[3-9]\\d{9}$", phone);
    }

    /**
     * 验证邮箱
     */
    public static boolean isValidEmail(String email) {
        if (StrUtil.isBlank(email)) {
            return false;
        }
        return Pattern.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", email);
    }
}
