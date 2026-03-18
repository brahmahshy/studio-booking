package com.studio.booking.common.interceptor;

import cn.hutool.core.util.StrUtil;
import com.studio.booking.common.annotation.IgnoreAuth;
import com.studio.booking.common.constant.ErrorCode;
import com.studio.booking.common.exception.BusinessException;
import com.studio.booking.common.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT拦截器 - 验证Token
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 如果不是方法，直接放行
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // 检查是否有@IgnoreAuth注解
        if (handlerMethod.hasMethodAnnotation(IgnoreAuth.class)) {
            return true;
        }

        // 获取Token
        String token = getToken(request);
        if (StrUtil.isBlank(token)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "请先登录");
        }

        // 验证Token
        if (!jwtUtils.validateToken(token)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "登录已过期，请重新登录");
        }

        // 解析用户信息
        Claims claims = jwtUtils.parseToken(token);
        Long userId = claims.get("userId", Long.class);
        String username = claims.get("username", String.class);
        Integer role = claims.get("role", Integer.class);

        // 将用户信息存入请求属性
        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        request.setAttribute("role", role);

        log.debug("JWT验证通过: userId={}, username={}", userId, username);

        return true;
    }

    /**
     * 从请求中获取Token
     */
    private String getToken(HttpServletRequest request) {
        // 优先从Header中获取
        String token = request.getHeader("Authorization");
        if (StrUtil.isNotBlank(token) && token.startsWith("Bearer ")) {
            return token.substring(7);
        }

        // 其次从参数中获取
        token = request.getParameter("token");
        if (StrUtil.isNotBlank(token)) {
            return token;
        }

        return null;
    }
}
