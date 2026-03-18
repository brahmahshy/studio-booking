package com.studio.booking.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.studio.booking.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
