package com.studio.booking.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studio.booking.common.result.Result;
import com.studio.booking.entity.MemberCard;
import com.studio.booking.entity.MemberTransaction;
import com.studio.booking.service.MemberService;
import com.studio.booking.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 会员控制器
 */
@Tag(name = "会员管理")
@RestController
@RequestMapping("/api/v1/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final UserService userService;

    @Operation(summary = "获取会员卡列表")
    @GetMapping("/cards")
    public Result<IPage<MemberCard>> getMemberCards(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<MemberCard> page = new Page<>(pageNum, pageSize);
        return Result.success(memberService.getMemberCards(page));
    }

    @Operation(summary = "购买/续费会员卡")
    @PostMapping("/buy")
    public Result<Void> buyMemberCard(@RequestParam Long cardId) {
        Long userId = userService.getCurrentUserId();
        memberService.buyMemberCard(userId, cardId);
        return Result.success();
    }

    @Operation(summary = "充值余额")
    @PostMapping("/recharge")
    public Result<Void> recharge(@RequestParam BigDecimal amount) {
        Long userId = userService.getCurrentUserId();
        memberService.recharge(userId, amount);
        return Result.success();
    }

    @Operation(summary = "获取交易记录")
    @GetMapping("/transactions")
    public Result<IPage<MemberTransaction>> getTransactions(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = userService.getCurrentUserId();
        Page<MemberTransaction> page = new Page<>(pageNum, pageSize);
        return Result.success(memberService.getTransactions(userId, page));
    }

    @Operation(summary = "获取当前会员信息")
    @GetMapping("/my-card")
    public Result<MemberCard> getMyMemberCard() {
        Long userId = userService.getCurrentUserId();
        return Result.success(memberService.getUserMemberCard(userId));
    }
}
