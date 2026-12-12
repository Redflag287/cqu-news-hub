package com.cqu.news.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Data
public class StatsDTO {
    private long totalArticles;
    private long totalViews;
    private long todayCount;
    private long weekCount;
    private long favoriteCount;
    private Map<String, Long> categoryCounts = new LinkedHashMap<>();
    private List<CategoryItem> categories = new ArrayList<>();
    private List<TrendPoint> trend = new ArrayList<>();
    private List<WordItem> keywords = new ArrayList<>();
    private LocalDateTime lastCrawlTime;
    private boolean crawling;
}
