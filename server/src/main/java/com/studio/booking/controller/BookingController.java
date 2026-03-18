package com.studio.booking.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studio.booking.common.annotation.IgnoreAuth;
import com.studio.booking.common.result.Result;
import com.studio.booking.dto.request.BookingRequest;
import com.studio.booking.entity.Booking;
import com.studio.booking.service.BookingService;
import com.studio.booking.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 预约控制器
 */
@Tag(name = "预约管理")
@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final UserService userService;

    @Operation(summary = "获取可预约时段")
    @IgnoreAuth
    @GetMapping("/available")
    public Result<List<String>> getAvailableTimeSlots(
            @RequestParam Long studioId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(bookingService.getAvailableTimeSlots(studioId, date));
    }

    @Operation(summary = "创建预约")
    @PostMapping
    public Result<Booking> createBooking(@Valid @RequestBody BookingRequest request) {
        Long userId = userService.getCurrentUserId();
        return Result.success(bookingService.createBooking(userId, request));
    }

    @Operation(summary = "获取我的预约列表")
    @GetMapping
    public Result<IPage<Booking>> getMyBookings(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Long userId = userService.getCurrentUserId();
        Page<Booking> page = new Page<>(pageNum, pageSize);
        return Result.success(bookingService.getUserBookings(userId, page, status));
    }

    @Operation(summary = "获取预约详情")
    @GetMapping("/{id}")
    public Result<Booking> getBookingDetail(@PathVariable Long id) {
        return Result.success(bookingService.getBookingDetail(id));
    }

    @Operation(summary = "取消预约")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelBooking(@PathVariable Long id) {
        Long userId = userService.getCurrentUserId();
        bookingService.cancelBooking(id, userId);
        return Result.success();
    }
}
