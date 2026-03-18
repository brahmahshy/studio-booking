package com.studio.booking.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.studio.booking.dto.response.UserInfoResponse;
import com.studio.booking.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 获取当前用户ID
     */
    Long getCurrentUserId();

    /**
     * 获取当前用户
     */
    User getCurrentUser();

    /**
     * 获取当前用户信息
     */
    UserInfoResponse getCurrentUserInfo();

    /**
     * 更新用户信息
     */
    void updateUserInfo(UserInfoResponse request);

    /**
     * 申请成为认证摄影师
     */
    void applyAsPhotographer();
}
