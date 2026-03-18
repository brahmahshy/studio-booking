package com.studio.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studio.booking.common.constant.ErrorCode;
import com.studio.booking.common.exception.BusinessException;
import com.studio.booking.entity.MemberCard;
import com.studio.booking.entity.MemberTransaction;
import com.studio.booking.entity.User;
import com.studio.booking.enums.MemberLevelEnum;
import com.studio.booking.mapper.MemberCardMapper;
import com.studio.booking.mapper.MemberTransactionMapper;
import com.studio.booking.service.MemberService;
import com.studio.booking.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 会员服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberServiceImpl extends ServiceImpl<MemberCardMapper, MemberCard> implements MemberService {

    private final MemberTransactionMapper memberTransactionMapper;
    private final UserService userService;

    @Override
    public IPage<MemberCard> getMemberCards(Page<MemberCard> page) {
        return page(page, new LambdaQueryWrapper<MemberCard>()
                .eq(MemberCard::getStatus, true)
                .orderByAsc(MemberCard::getSort)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void buyMemberCard(Long userId, Long cardId) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        MemberCard card = getById(cardId);
        if (card == null || !card.getStatus()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "会员卡不存在或已下架");
        }

        // 检查余额是否足够
        if (user.getBalance().compareTo(card.getPrice()) < 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "余额不足，请先充值");
        }

        // 扣减余额
        user.setBalance(user.getBalance().subtract(card.getPrice()));

        // 更新会员等级
        user.setMemberLevel(MemberLevelEnum.values()[card.getLevel()]);

        userService.updateById(user);

        // 记录交易
        MemberTransaction transaction = new MemberTransaction();
        transaction.setUserId(userId);
        transaction.setMemberCardId(cardId);
        transaction.setType(2); // 消费
        transaction.setAmount(card.getPrice().negate());
        transaction.setBalance(user.getBalance());
        transaction.setRemark("购买会员卡: " + card.getName());
        memberTransactionMapper.insert(transaction);

        log.info("用户购买会员卡: userId={}, cardId={}, amount={}", userId, cardId, card.getPrice());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recharge(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "充值金额必须大于0");
        }

        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        // 增加余额
        user.setBalance(user.getBalance().add(amount));
        userService.updateById(user);

        // 记录交易
        MemberTransaction transaction = new MemberTransaction();
        transaction.setUserId(userId);
        transaction.setType(1); // 充值
        transaction.setAmount(amount);
        transaction.setBalance(user.getBalance());
        transaction.setRemark("余额充值");
        memberTransactionMapper.insert(transaction);

        log.info("用户充值: userId={}, amount={}", userId, amount);
    }

    @Override
    public IPage<MemberTransaction> getTransactions(Long userId, Page<MemberTransaction> page) {
        return memberTransactionMapper.selectPage(page, new LambdaQueryWrapper<MemberTransaction>()
                .eq(MemberTransaction::getUserId, userId)
                .orderByDesc(MemberTransaction::getCreatedAt)
        );
    }

    @Override
    public MemberCard getUserMemberCard(Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return null;
        }

        // 根据会员等级获取会员卡信息
        int level = user.getMemberLevel().getCode();
        if (level == 0) {
            return null; // 普通用户没有会员卡
        }

        return getOne(new LambdaQueryWrapper<MemberCard>()
                .eq(MemberCard::getLevel, level)
                .eq(MemberCard::getStatus, true)
        );
    }

    @Override
    public BigDecimal calculateDiscount(Long userId, BigDecimal originalAmount) {
        MemberCard memberCard = getUserMemberCard(userId);
        if (memberCard == null) {
            return originalAmount; // 无折扣
        }

        // 计算折扣价
        return originalAmount.multiply(memberCard.getDiscount());
    }
}
