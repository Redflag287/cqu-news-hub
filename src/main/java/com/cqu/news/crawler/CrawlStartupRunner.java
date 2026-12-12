package com.cqu.news.crawler;

import com.cqu.news.config.CrawlerProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** 应用启动后按需触发一次增量采集（通过代理调用，确保 @Async 生效）。 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CrawlStartupRunner implements ApplicationRunner {
    private final CrawlService crawlService;
    private final CrawlerProperties properties;
    private final KeywordIndexer keywordIndexer;

    @Override
    public void run(ApplicationArguments args) {
        // 按当前过滤规则重建词频，同时清理历史数据中混入的纯标点等无效词条
        keywordIndexer.rebuild();
        if (properties.isCrawlOnStartup()) {
            log.info("启动后台增量采集任务...");
            crawlService.triggerAsync();
        }
    }
}
