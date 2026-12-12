package com.cqu.news.crawler;

import com.cqu.news.config.CrawlerProperties;

import java.util.List;

/**
 * 页面解析策略接口。
 * 若目标站点结构改版，只需新增一个实现类并替换 Bean，调度与持久化代码无需改动。
 */
public interface NewsParser {
    List<NewsLink> parseList(String html, CrawlerProperties.Category category, String baseUrl);

    /** 返回栏目总页数；无法识别时返回 1。 */
    int parseTotalPages(String html);

    ParsedNews parseDetail(String html, String absoluteUrl);
}
