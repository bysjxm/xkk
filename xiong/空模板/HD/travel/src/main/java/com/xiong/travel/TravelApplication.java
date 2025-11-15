package com.xiong.travel;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.xiong.travel.mapper") // 扫描mapper接口
public class TravelApplication {
    private static final Logger logger = LoggerFactory.getLogger(TravelApplication.class);

    public static void main(String[] args) {
        logger.info("正在启动 Travel 服务");
        SpringApplication.run(TravelApplication.class, args);
        logger.info("Travel 服务启动成功");
    }

}
