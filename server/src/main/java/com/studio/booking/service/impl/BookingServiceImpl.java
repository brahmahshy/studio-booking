package com.studio.booking.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studio.booking.common.constant.ErrorCode;
import com.studio.booking.common.exception.BusinessException;
import com.studio.booking.dto.request.BookingRequest;
import com.studio.booking.entity.Booking;
import com.studio.booking.entity.Studio;
import com.studio.booking.entity.User;
import com.studio.booking.enums.BookingStatusEnum;
import com.studio.booking.mapper.BookingMapper;
import com.studio.booking.service.BookingService;
import com.studio.booking.service.StudioService;
import com.studio.booking.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl extends ServiceImpl<BookingMapper, Booking> implements BookingService {

    private final StudioService studioService;
    private final UserService userService;

    // 营业时间配置（可配置化）
    private static final int BUSINESS_START_HOUR = 9;
    private static final int BUSINESS_END_HOUR = 22;
    private static final int TIME_SLOT_DURATION = 1; // 时段间隔1小时

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Booking createBooking(Long userId, BookingRequest request) {
        // 校验场景
        Studio studio = studioService.getById(request.getStudioId());
        if (studio == null) {
            throw new BusinessException(ErrorCode.STUDIO_NOT_FOUND, "场景不存在");
        }
        if (!studio.getStatus()) {
            throw new BusinessException(ErrorCode.STUDIO_OFFLINE, "场景已下架");
        }

        // 校验日期（不能预约过去的时间）
        if (request.getBookingDate().isBefore(LocalDate.now())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "不能预约过去的时间");
        }

        // 校验时间
        LocalTime startTime = LocalTime.parse(request.getTimeStart());
        LocalTime endTime = LocalTime.parse(request.getTimeEnd());

        if (startTime.getHour() < BUSINESS_START_HOUR || endTime.getHour() > BUSINESS_END_HOUR) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "预约时间不在营业范围内");
        }
        if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "结束时间必须大于开始时间");
        }

        // 检查时间段是否已被预约
        long count = count(new LambdaQueryWrapper<Booking>()
                .eq(Booking::getStudioId, request.getStudioId())
                .eq(Booking::getBookingDate, request.getBookingDate())
                .eq(Booking::getStatus, BookingStatusEnum.APPROVED)
                .and(w -> w
                        .le(Booking::getTimeStart, request.getTimeStart())
                        .ge(Booking::getTimeEnd, request.getTimeEnd())
                )
        );

        if (count > 0) {
            throw new BusinessException(ErrorCode.BOOKING_TIME_CONFLICT, "该时段已被预约");
        }

        // 创建预约
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setStudioId(request.getStudioId());
        booking.setBookingDate(request.getBookingDate());
        booking.setTimeStart(request.getTimeStart());
        booking.setTimeEnd(request.getTimeEnd());
        booking.setType(request.getType());
        booking.setPeopleCount(request.getPeopleCount());
        booking.setRemark(request.getRemark());
        booking.setStatus(BookingStatusEnum.PENDING);

        save(booking);

        log.info("创建预约: userId={}, studioId={}, date={}, time={}-{}",
                userId, request.getStudioId(), request.getBookingDate(),
                request.getTimeStart(), request.getTimeEnd());

        return booking;
    }

    @Override
    public List<String> getAvailableTimeSlots(Long studioId, LocalDate date) {
        // 获取已预约的时段
        List<Booking> bookings = list(new LambdaQueryWrapper<Booking>()
                .eq(Booking::getStudioId, studioId)
                .eq(Booking::getBookingDate, date)
                .eq(Booking::getStatus, BookingStatusEnum.APPROVED)
        );

        // 生成所有可用时段
        List<String> allSlots = new ArrayList<>();
        for (int hour = BUSINESS_START_HOUR; hour < BUSINESS_END_HOUR; hour++) {
            String timeSlot = String.format("%02d:00", hour);
            allSlots.add(timeSlot);
        }

        // 排除已预约的时段
        List<String> bookedSlots = bookings.stream()
                .flatMap(b -> {
                    int start = Integer.parseInt(b.getTimeStart().split(":")[0]);
                    int end = Integer.parseInt(b.getTimeEnd().split(":")[0]);
                    List<String> slots = new ArrayList<>();
                    for (int h = start; h < end; h++) {
                        slots.add(String.format("%02d:00", h));
                    }
                    return slots.stream();
                })
                .collect(Collectors.toList());

        // 返回可用时段（排除已预约）
        return allSlots.stream()
                .filter(slot -> !bookedSlots.contains(slot))
                .collect(Collectors.toList());
    }

    @Override
    public IPage<Booking> getUserBookings(Long userId, Page<Booking> page, Integer status) {
        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<Booking>()
                .eq(Booking::getUserId, userId)
                .orderByDesc(Booking::getCreatedAt);

        if (status != null) {
            wrapper.eq(Booking::getStatus, status);
        }

        return page(page, wrapper);
    }

    @Override
    public Booking getBookingDetail(Long id) {
        Booking booking = getById(id);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND, "预约不存在");
        }
        return booking;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveBooking(Long id) {
        Booking booking = getById(id);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND, "预约不存在");
        }
        if (booking.getStatus() != BookingStatusEnum.PENDING) {
            throw new BusinessException(ErrorCode.BOOKING_ALREADY_APPROVED, "预约状态不是待审核");
        }

        booking.setStatus(BookingStatusEnum.APPROVED);
        updateById(booking);

        log.info("审核通过预约: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectBooking(Long id, String reason) {
        Booking booking = getById(id);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND, "预约不存在");
        }
        if (booking.getStatus() != BookingStatusEnum.PENDING) {
            throw new BusinessException(ErrorCode.BOOKING_ALREADY_REJECTED, "预约状态不是待审核");
        }

        booking.setStatus(BookingStatusEnum.REJECTED);
        booking.setRemark((booking.getRemark() != null ? booking.getRemark() + "\n" : "")
                + "拒绝原因: " + reason);
        updateById(booking);

        log.info("审核拒绝预约: id={}, reason={}", id, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelBooking(Long id, Long userId) {
        Booking booking = getById(id);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND, "预约不存在");
        }
        if (!booking.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权取消此预约");
        }
        if (booking.getStatus() != BookingStatusEnum.PENDING
                && booking.getStatus() != BookingStatusEnum.APPROVED) {
            throw new BusinessException(ErrorCode.BOOKING_CANNOT_CANCEL, "当前状态无法取消");
        }

        booking.setStatus(BookingStatusEnum.CANCELLED);
        updateById(booking);

        log.info("取消预约: id={}, userId={}", id, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeBooking(Long id) {
        Booking booking = getById(id);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND, "预约不存在");
        }
        if (booking.getStatus() != BookingStatusEnum.APPROVED) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "只有已通过的预约才能完成");
        }

        booking.setStatus(BookingStatusEnum.COMPLETED);
        updateById(booking);

        // TODO: 发放积分
        User user = userService.getById(booking.getUserId());
        if (user != null) {
            // 假设消费1元发放1积分
            // 实际需要根据订单金额计算
            user.setPoints(user.getPoints() + 10);
            userService.updateById(user);
        }

        log.info("完成预约: id={}", id);
    }
}
