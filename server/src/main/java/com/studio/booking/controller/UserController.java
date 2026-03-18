package com.studio.booking.controller;

import com.studio.booking.common.annotation.IgnoreAuth;
import com.studio.booking.common.result.Result;
import com.studio.booking.dto.response.UserInfoResponse;
import com.studio.booking.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/me")
    public Result<UserInfoResponse> getCurrentUser() {
        return Result.success(userService.getCurrentUserInfo());
    }

    @Operation(summary = "更新用户信息")
    @PutMapping("/me")
    public Result<Void> updateUserInfo(@RequestBody UserInfoResponse request) {
        userService.updateUserInfo(request);
        return Result.success();
    }

    @Operation(summary = "申请成为认证摄影师")
    @PostMapping("/photographer-apply")
    public Result<Void> applyAsPhotographer() {
        userService.applyAsPhotographer();
        return Result.success();
    }
}
