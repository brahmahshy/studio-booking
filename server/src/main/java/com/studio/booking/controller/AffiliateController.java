package com.studio.booking.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studio.booking.common.result.Result;
import com.studio.booking.entity.AffiliateRecord;
import com.studio.booking.service.AffiliateService;
import com.studio.booking.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 分销控制器
 */
@Tag(name = "分销管理")
@RestController
@RequestMapping("/api/v1/affiliate")
@RequiredArgsConstructor
public class AffiliateController {

    private final AffiliateService affiliateService;
    private final UserService userService;

    @Operation(summary = "绑定邀请关系")
    @PostMapping("/bind")
    public Result<Void> bindReferrer(@RequestParam String referralCode) {
        Long userId = userService.getCurrentUserId();
        affiliateService.bindReferrer(userId, referralCode);
        return Result.success();
    }

    @Operation(summary = "获取分销统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getAffiliateStats() {
        Long userId = userService.getCurrentUserId();
        return Result.success(affiliateService.getAffiliateStats(userId));
    }

    @Operation(summary = "获取分销记录")
    @GetMapping("/records")
    public Result<IPage<AffiliateRecord>> getAffiliateRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = userService.getCurrentUserId();
        Page<AffiliateRecord> page = new Page<>(pageNum, pageSize);
        return Result.success(affiliateService.getAffiliateRecords(userId, page));
    }

    @Operation(summary = "申请提现")
    @PostMapping("/withdraw")
    public Result<Void> applyWithdraw(@RequestParam BigDecimal amount) {
        Long userId = userService.getCurrentUserId();
        affiliateService.applyWithdraw(userId, amount);
        return Result.success();
    }

    @Operation(summary = "获取推广链接")
    @GetMapping("/link")
    public Result<String> getPromotionLink() {
        Long userId = userService.getCurrentUserId();
        return Result.success(affiliateService.getPromotionLink(userId));
    }
}
