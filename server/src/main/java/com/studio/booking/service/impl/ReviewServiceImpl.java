package com.studio.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studio.booking.common.constant.ErrorCode;
import com.studio.booking.common.exception.BusinessException;
import com.studio.booking.entity.Booking;
import com.studio.booking.entity.Review;
import com.studio.booking.enums.BookingStatusEnum;
import com.studio.booking.mapper.ReviewMapper;
import com.studio.booking.service.BookingService;
import com.studio.booking.service.ReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 评价服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    private final BookingService bookingService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Review createReview(Long userId, Long bookingId, Integer rating, String content, String images) {
        // 校验预约
        Booking booking = bookingService.getById(bookingId);
        if (booking == null) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND, "预约不存在");
        }
        if (!booking.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权评价此预约");
        }
        if (booking.getStatus() != BookingStatusEnum.COMPLETED) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "只有已完成的预约才能评价");
        }

        // 检查是否已评价
        long count = count(new LambdaQueryWrapper<Review>()
                .eq(Review::getBookingId, bookingId)
        );
        if (count > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "该预约已评价");
        }

        // 创建评价
        Review review = new Review();
        review.setBookingId(bookingId);
        review.setUserId(userId);
        review.setStudioId(booking.getStudioId());
        review.setRating(rating);
        review.setContent(content);
        review.setImages(images);
        review.setStatus(true);

        save(review);

        log.info("创建评价: bookingId={}, studioId={}, rating={}", bookingId, booking.getStudioId(), rating);
        return review;
    }

    @Override
    public IPage<Review> getStudioReviews(Long studioId, Page<Review> page) {
        return page(page, new LambdaQueryWrapper<Review>()
                .eq(Review::getStudioId, studioId)
                .eq(Review::getStatus, true)
                .orderByDesc(Review::getCreatedAt)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replyReview(Long id, String reply) {
        Review review = getById(id);
        if (review == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "评价不存在");
        }

        review.setReply(reply);
        updateById(review);

        log.info("回复评价: id={}, reply={}", id, reply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReviewStatus(Long id, Boolean status) {
        Review review = getById(id);
        if (review == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "评价不存在");
        }

        review.setStatus(status);
        updateById(review);

        log.info("更新评价状态: id={}, status={}", id, status);
    }
}
