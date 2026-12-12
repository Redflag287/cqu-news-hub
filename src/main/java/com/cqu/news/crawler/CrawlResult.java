package com.cqu.news.crawler;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 单个栏目 / 整次采集的结果摘要。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CrawlResult {
    private String categoryCode;
    private String categoryName;
    private int totalFound;
    private int newCount;
    private int failedCount;
    private boolean success;
    private String message;
}
