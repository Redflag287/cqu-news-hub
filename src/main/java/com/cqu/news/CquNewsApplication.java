package com.cqu.news;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 重庆大学新闻聚合平台启动类。
 * EnableScheduling 支撑定时增量爬取；EnableAsync 支撑手动爬取时接口立即返回。
 */
@SpringBootApplication
@EnableScheduling
@EnableAsync
public class CquNewsApplication {
    public static void main(String[] args) {
        SpringApplication.run(CquNewsApplication.class, args);
    }
}
