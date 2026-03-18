package com.studio.booking.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.studio.booking.entity.Review;

/**
 * 评价服务接口
 */
public interface ReviewService extends IService<Review> {

    /**
     * 创建评价
     */
    Review createReview(Long userId, Long bookingId, Integer rating, String content, String images);

    /**
     * 获取场景评价列表
     */
    IPage<Review> getStudioReviews(Long studioId, Page<Review> page);

    /**
     * 回复评价
     */
    void replyReview(Long id, String reply);

    /**
     * 显示/隐藏评价
     */
    void updateReviewStatus(Long id, Boolean status);
}
