package com.studio.booking.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studio.booking.common.annotation.IgnoreAuth;
import com.studio.booking.common.result.Result;
import com.studio.booking.dto.request.StudioRequest;
import com.studio.booking.dto.response.StudioDetailResponse;
import com.studio.booking.entity.Studio;
import com.studio.booking.service.StudioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 场景控制器
 */
@Tag(name = "场景管理")
@RestController
@RequestMapping("/api/v1/studios")
@RequiredArgsConstructor
public class StudioController {

    private final StudioService studioService;

    @Operation(summary = "获取场景列表")
    @IgnoreAuth
    @GetMapping
    public Result<IPage<Studio>> getStudioList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean status) {
        Page<Studio> page = new Page<>(pageNum, pageSize);
        return Result.success(studioService.getStudioPage(page, category, keyword, status));
    }

    @Operation(summary = "获取场景详情")
    @IgnoreAuth
    @GetMapping("/{id}")
    public Result<StudioDetailResponse> getStudioDetail(@PathVariable Long id) {
        return Result.success(studioService.getStudioDetail(id));
    }
}
