package com.studio.booking;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 摄影棚预约小程序后端启动类
 */
@SpringBootApplication
@MapperScan("com.studio.booking.mapper")
public class StudioBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudioBookingApplication.class, args);
    }
}
