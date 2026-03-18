package com.studio.booking.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studio.booking.entity.MemberCard;
import com.studio.booking.entity.MemberTransaction;

import java.math.BigDecimal;

/**
 * 会员服务接口
 */
public interface MemberService {

    /**
     * 获取会员卡列表
     */
    IPage<MemberCard> getMemberCards(Page<MemberCard> page);

    /**
     * 购买/续费会员卡
     */
    void buyMemberCard(Long userId, Long cardId);

    /**
     * 充值余额
     */
    void recharge(Long userId, BigDecimal amount);

    /**
     * 获取交易记录
     */
    IPage<MemberTransaction> getTransactions(Long userId, Page<MemberTransaction> page);

    /**
     * 获取用户当前会员信息
     */
    MemberCard getUserMemberCard(Long userId);

    /**
     * 计算订单折扣
     */
    BigDecimal calculateDiscount(Long userId, BigDecimal originalAmount);
}
