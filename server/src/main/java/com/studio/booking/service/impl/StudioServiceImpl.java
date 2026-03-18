package com.studio.booking.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studio.booking.common.constant.ErrorCode;
import com.studio.booking.common.exception.BusinessException;
import com.studio.booking.dto.request.StudioRequest;
import com.studio.booking.dto.response.StudioDetailResponse;
import com.studio.booking.entity.Studio;
import com.studio.booking.mapper.StudioMapper;
import com.studio.booking.service.StudioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 场景服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudioServiceImpl extends ServiceImpl<StudioMapper, Studio> implements StudioService {

    @Override
    public IPage<Studio> getStudioPage(Page<Studio> page, String category, String keyword, Boolean status) {
        LambdaQueryWrapper<Studio> wrapper = new LambdaQueryWrapper<>();

        // 分类筛选
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(Studio::getCategory, category);
        }

        // 关键词搜索
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w
                    .like(Studio::getName, keyword)
                    .or()
                    .like(Studio::getDescription, keyword)
            );
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(Studio::getStatus, status);
        }

        wrapper.orderByDesc(Studio::getSort, Studio::getCreatedAt);

        return page(page, wrapper);
    }

    @Override
    public StudioDetailResponse getStudioDetail(Long id) {
        Studio studio = getById(id);
        if (studio == null) {
            throw new BusinessException(ErrorCode.STUDIO_NOT_FOUND, "场景不存在");
        }

        return convertToDetailResponse(studio);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createStudio(StudioRequest request) {
        Studio studio = new Studio();
        BeanUtil.copyProperties(request, studio);
        save(studio);
        log.info("创建场景: id={}, name={}", studio.getId(), studio.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStudio(Long id, StudioRequest request) {
        Studio studio = getById(id);
        if (studio == null) {
            throw new BusinessException(ErrorCode.STUDIO_NOT_FOUND, "场景不存在");
        }

        BeanUtil.copyProperties(request, studio, "id", "createdAt", "updatedAt");
        updateById(studio);
        log.info("更新场景: id={}, name={}", id, studio.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStudio(Long id) {
        Studio studio = getById(id);
        if (studio == null) {
            throw new BusinessException(ErrorCode.STUDIO_NOT_FOUND, "场景不存在");
        }

        removeById(id);
        log.info("删除场景: id={}, name={}", id, studio.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStudioStatus(Long id, Boolean status) {
        Studio studio = getById(id);
        if (studio == null) {
            throw new BusinessException(ErrorCode.STUDIO_NOT_FOUND, "场景不存在");
        }

        studio.setStatus(status);
        updateById(studio);
        log.info("更新场景状态: id={}, status={}", id, status);
    }

    /**
     * 转换为详情响应
     */
    private StudioDetailResponse convertToDetailResponse(Studio studio) {
        StudioDetailResponse response = new StudioDetailResponse();
        BeanUtil.copyProperties(studio, response);

        // 解析JSON字段
        if (StrUtil.isNotBlank(studio.getImages())) {
            response.setImages(JSON.parseArray(studio.getImages(), String.class));
        }
        if (StrUtil.isNotBlank(studio.getEquipment())) {
            response.setEquipment(JSON.parseArray(studio.getEquipment(), String.class));
        }

        // TODO: 查询评分和评价数量
        response.setRating(4.8);
        response.setReviewCount(0);

        return response;
    }
}
