package com.studio.booking.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studio.booking.entity.AffiliateRecord;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 分销服务接口
 */
public interface AffiliateService {

    /**
     * 绑定分销关系
     */
    void bindReferrer(Long userId, String referralCode);

    /**
     * 获取分销统计
     */
    Map<String, Object> getAffiliateStats(Long userId);

    /**
     * 获取分销记录
     */
    IPage<AffiliateRecord> getAffiliateRecords(Long userId, Page<AffiliateRecord> page);

    /**
     * 申请提现
     */
    void applyWithdraw(Long userId, BigDecimal amount);

    /**
     * 获取推广链接/二维码
     */
    String getPromotionLink(Long userId);
}
