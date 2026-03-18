package com.studio.booking.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studio.booking.common.result.Result;
import com.studio.booking.entity.Booking;
import com.studio.booking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

/**
 * 预约管理控制器
 */
@Tag(name = "预约管理（管理端）")
@RestController
@RequestMapping("/api/v1/admin/bookings")
@RequiredArgsConstructor
public class BookingManageController {

    private final BookingService bookingService;

    @Operation(summary = "获取预约列表（管理端）")
    @GetMapping
    public Result<IPage<Booking>> getBookingList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        // TODO: 实现更复杂的查询条件
        Page<Booking> page = new Page<>(pageNum, pageSize);
        // 简化实现
        return Result.success(bookingService.page(page));
    }

    @Operation(summary = "获取预约详情（管理端）")
    @GetMapping("/{id}")
    public Result<Booking> getBookingDetail(@PathVariable Long id) {
        return Result.success(bookingService.getBookingDetail(id));
    }

    @Operation(summary = "审核通过预约")
    @PutMapping("/{id}/approve")
    public Result<Void> approveBooking(@PathVariable Long id) {
        bookingService.approveBooking(id);
        return Result.success();
    }

    @Operation(summary = "审核拒绝预约")
    @PutMapping("/{id}/reject")
    public Result<Void> rejectBooking(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String reason = request.get("reason");
        bookingService.rejectBooking(id, reason);
        return Result.success();
    }

    @Operation(summary = "完成预约")
    @PutMapping("/{id}/complete")
    public Result<Void> completeBooking(@PathVariable Long id) {
        bookingService.completeBooking(id);
        return Result.success();
    }
}
