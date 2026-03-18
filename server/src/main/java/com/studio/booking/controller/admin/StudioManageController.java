package com.studio.booking.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studio.booking.common.result.Result;
import com.studio.booking.dto.request.StudioRequest;
import com.studio.booking.entity.Studio;
import com.studio.booking.service.StudioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 场景管理控制器
 */
@Tag(name = "场景管理（管理端）")
@RestController
@RequestMapping("/api/v1/admin/studios")
@RequiredArgsConstructor
public class StudioManageController {

    private final StudioService studioService;

    @Operation(summary = "获取场景列表（管理端）")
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

    @Operation(summary = "获取场景详情（管理端）")
    @GetMapping("/{id}")
    public Result<Studio> getStudioDetail(@PathVariable Long id) {
        return Result.success(studioService.getById(id));
    }

    @Operation(summary = "创建场景")
    @PostMapping
    public Result<Void> createStudio(@Valid @RequestBody StudioRequest request) {
        studioService.createStudio(request);
        return Result.success();
    }

    @Operation(summary = "更新场景")
    @PutMapping("/{id}")
    public Result<Void> updateStudio(@PathVariable Long id, @Valid @RequestBody StudioRequest request) {
        studioService.updateStudio(id, request);
        return Result.success();
    }

    @Operation(summary = "删除场景")
    @DeleteMapping("/{id}")
    public Result<Void> deleteStudio(@PathVariable Long id) {
        studioService.deleteStudio(id);
        return Result.success();
    }

    @Operation(summary = "更新场景状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStudioStatus(@PathVariable Long id, @RequestParam Boolean status) {
        studioService.updateStudioStatus(id, status);
        return Result.success();
    }
}
