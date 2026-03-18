package com.studio.booking.service;

import com.studio.booking.dto.request.LoginRequest;
import com.studio.booking.dto.request.RegisterRequest;
import com.studio.booking.dto.response.LoginResponse;
import com.studio.booking.dto.response.UserInfoResponse;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 账号密码登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 注册
     */
    void register(RegisterRequest request);

    /**
     * 微信登录
     */
    LoginResponse wechatLogin(String code);

    /**
     * 刷新Token
     */
    LoginResponse refreshToken(String refreshToken);

    /**
     * 发送验证码
     */
    void sendVerifyCode(String phone);

    /**
     * 验证验证码
     */
    boolean verifyCode(String phone, String code);
}
