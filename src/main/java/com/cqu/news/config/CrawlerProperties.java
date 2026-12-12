package com.cqu.news.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 爬虫相关配置，与 application.yml 中 cqu.news 前缀绑定。
 * 集中管理站点地址、请求节流、栏目清单，避免硬编码散落。
 */
@Data
@Component
@ConfigurationProperties(prefix = "cqu.news")
public class CrawlerProperties {
    private String baseUrl = "https://www.cqu.edu.cn/";
    private String userAgent = "Mozilla/5.0";
    private int connectTimeoutMs = 12000;
    private int requestDelayMs = 350;
    private int maxPages = 30;
    private boolean crawlOnStartup = true;
    private boolean scheduleEnabled = true;
    private String cron = "0 0 7 * * *";
    private List<Category> categories = new ArrayList<>();

    @Data
    public static class Category {
        private String code;
        private String name;
        private String path;
    }
}
