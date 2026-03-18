package com.studio.booking.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.studio.booking.dto.request.StudioRequest;
import com.studio.booking.dto.response.StudioDetailResponse;
import com.studio.booking.entity.Studio;

/**
 * 场景服务接口
 */
public interface StudioService extends IService<Studio> {

    /**
     * 分页查询场景列表
     */
    IPage<Studio> getStudioPage(Page<Studio> page, String category, String keyword, Boolean status);

    /**
     * 获取场景详情
     */
    StudioDetailResponse getStudioDetail(Long id);

    /**
     * 创建场景
     */
    void createStudio(StudioRequest request);

    /**
     * 更新场景
     */
    void updateStudio(Long id, StudioRequest request);

    /**
     * 删除场景
     */
    void deleteStudio(Long id);

    /**
     * 更新场景状态
     */
    void updateStudioStatus(Long id, Boolean status);
}
