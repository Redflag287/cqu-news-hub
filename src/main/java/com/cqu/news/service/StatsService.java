package com.cqu.news.service;

import com.cqu.news.config.CrawlerProperties;
import com.cqu.news.crawler.CrawlService;
import com.cqu.news.dto.CategoryItem;
import com.cqu.news.dto.StatsDTO;
import com.cqu.news.dto.TrendPoint;
import com.cqu.news.dto.WordItem;
import com.cqu.news.entity.CrawlLog;
import com.cqu.news.repository.CrawlLogRepository;
import com.cqu.news.repository.FavoriteRepository;
import com.cqu.news.repository.NewsArticleRepository;
import com.cqu.news.repository.WordStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

/** 首页数据看板的统计聚合服务。 */
@Service
@RequiredArgsConstructor
public class StatsService {
    private final NewsArticleRepository articleRepository;
    private final WordStatRepository wordStatRepository;
    private final CrawlLogRepository crawlLogRepository;
    private final FavoriteRepository favoriteRepository;
    private final CrawlerProperties properties;
    private final CrawlService crawlService;

    public StatsDTO overview() {
        StatsDTO dto = new StatsDTO();
        dto.setTotalArticles(articleRepository.count());
        Long views = articleRepository.sumViewCount();
        dto.setTotalViews(views == null ? 0 : views);
        dto.setTodayCount(articleRepository.countByPublishDateGreaterThanEqual(LocalDate.now()));
        dto.setWeekCount(articleRepository.countByPublishDateGreaterThanEqual(LocalDate.now().minusDays(7)));
        dto.setFavoriteCount(favoriteRepository.count());
        dto.setCrawling(crawlService.isRunning());

        List<CategoryItem> categories = new ArrayList<>();
        for (CrawlerProperties.Category c : properties.getCategories()) {
            long count = articleRepository.countByCategoryCode(c.getCode());
            categories.add(new CategoryItem(c.getCode(), c.getName(), count));
            dto.getCategoryCounts().put(c.getCode(), count);
        }
        dto.setCategories(categories);

        LocalDate today = LocalDate.now();
        Map<LocalDate, Long> counts = new HashMap<>();
        for (Object[] row : articleRepository.countGroupByDate(today.minusDays(29))) {
            if (row[0] instanceof LocalDate d && row[1] instanceof Number n) {
                counts.put(d, n.longValue());
            }
        }
        for (int i = 29; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            dto.getTrend().add(new TrendPoint(d, counts.getOrDefault(d, 0L)));
        }
        wordStatRepository.findTop60ByOrderByFrequencyDesc().forEach(w ->
                dto.getKeywords().add(new WordItem(w.getWord(), w.getFrequency())));
        List<CrawlLog> logs = crawlLogRepository.findTop1ByOrderByIdDesc();
        if (!logs.isEmpty()) dto.setLastCrawlTime(logs.get(0).getEndTime());
        return dto;
    }
}
