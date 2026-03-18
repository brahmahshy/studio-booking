package com.studio.booking.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.studio.booking.dto.request.BookingRequest;
import com.studio.booking.entity.Booking;

import java.time.LocalDate;
import java.util.List;

/**
 * 预约服务接口
 */
public interface BookingService extends IService<Booking> {

    /**
     * 创建预约
     */
    Booking createBooking(Long userId, BookingRequest request);

    /**
     * 获取可预约时段
     */
    List<String> getAvailableTimeSlots(Long studioId, LocalDate date);

    /**
     * 获取用户预约列表
     */
    IPage<Booking> getUserBookings(Long userId, Page<Booking> page, Integer status);

    /**
     * 获取预约详情
     */
    Booking getBookingDetail(Long id);

    /**
     * 审核通过
     */
    void approveBooking(Long id);

    /**
     * 审核拒绝
     */
    void rejectBooking(Long id, String reason);

    /**
     * 取消预约
     */
    void cancelBooking(Long id, Long userId);

    /**
     * 完成预约
     */
    void completeBooking(Long id);
}
