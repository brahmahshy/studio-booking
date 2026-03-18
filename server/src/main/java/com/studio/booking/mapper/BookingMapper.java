package com.studio.booking.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.studio.booking.entity.Booking;
import org.apache.ibatis.annotations.Mapper;

/**
 * 预约Mapper
 */
@Mapper
public interface BookingMapper extends BaseMapper<Booking> {
}
