package com.cqu.news.crawler;

import com.cqu.news.config.CrawlerProperties;
import com.cqu.news.dto.CrawlStatus;
import com.cqu.news.entity.CrawlLog;
import com.cqu.news.entity.NewsArticle;
import com.cqu.news.event.CrawlCompletedEvent;
import com.cqu.news.repository.CrawlLogRepository;
import com.cqu.news.repository.NewsArticleRepository;
import com.cqu.news.util.TextUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 采集编排服务（外观模式）。
 * 统一处理：分页遍历 -> 列表解析 -> 详情抓取 -> 去重入库 -> 日志 -> 事件通知。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CrawlService {
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final CrawlerProperties properties;
    private final NewsFetcher fetcher;
    private final NewsParser parser;
    private final NewsArticleRepository articleRepository;
    private final CrawlLogRepository logRepository;
    private final KeywordIndexer keywordIndexer;
    private final ApplicationEventPublisher eventPublisher;

    public boolean isRunning() {
        return running.get();
    }

    public CrawlStatus status() {
        List<CrawlLog> logs = logRepository.findTop1ByOrderByIdDesc();
        return new CrawlStatus(running.get(), logs.isEmpty() ? null : logs.get(0), LocalDateTime.now());
    }

    public List<CrawlLog> recentLogs() {
        return logRepository.findTop20ByOrderByIdDesc();
    }

    /** 手动触发：异步执行，接口可立即返回。 */
    @Async("crawlExecutor")
    public void triggerAsync() {
        if (!running.compareAndSet(false, true)) {
            log.info("已有采集任务在运行，忽略本次触发");
            return;
        }
        try {
            runAll();
        } finally {
            running.set(false);
        }
    }

    /** 定时任务：默认每天 07:00，可通过配置关闭。 */
    @Scheduled(cron = "${cqu.news.cron:0 0 7 * * *}")
    public void scheduledCrawl() {
        if (!properties.isScheduleEnabled()) return;
        if (!running.compareAndSet(false, true)) return;
        try {
            runAll();
        } finally {
            running.set(false);
        }
    }

    /** 同步执行全部栏目，返回汇总结果。 */
    public CrawlResult runAll() {
        int total = 0, created = 0, failed = 0;
        for (CrawlerProperties.Category category : properties.getCategories()) {
            CrawlResult one = crawlCategory(category);
            total += one.getTotalFound();
            created += one.getNewCount();
            failed += one.getFailedCount();
        }
        // 通知索引器重建词频（观察者模式）；即使没有新增也重建，保证停用词规则立即生效
        eventPublisher.publishEvent(new CrawlCompletedEvent(this, created));

        CrawlResult all = new CrawlResult();
        all.setCategoryCode("ALL");
        all.setCategoryName("全部栏目");
        all.setTotalFound(total);
        all.setNewCount(created);
        all.setFailedCount(failed);
        all.setSuccess(failed == 0);
        all.setMessage("采集完成：发现 " + total + " 条，新增 " + created + " 条，失败 " + failed + " 条");
        log.info(all.getMessage());
        return all;
    }

    /** 采集单个栏目。该校列表页为倒序分页：最新页无编号，上一页编号为 N-1。 */
    public CrawlResult crawlCategory(CrawlerProperties.Category category) {
        CrawlLog crawlLog = new CrawlLog();
        crawlLog.setCategoryCode(category.getCode());
        crawlLog.setCategoryName(category.getName());
        crawlLog.setStartTime(LocalDateTime.now());
        crawlLog.setStatus("RUNNING");
        crawlLog = logRepository.save(crawlLog);

        int total = 0, created = 0, failed = 0;
        String message = "";
        try {
            String base = properties.getBaseUrl();
            String listUrl = base + category.getPath();
            String firstHtml = fetcher.fetchHtml(listUrl);
            int pages = Math.min(parser.parseTotalPages(firstHtml), properties.getMaxPages());

            List<String> pageUrls = new ArrayList<>();
            pageUrls.add(listUrl);
            String dir = category.getPath().substring(0, category.getPath().lastIndexOf('/') + 1);
            for (int n = Math.max(pages - 1, 1); n >= 1; n--) {
                pageUrls.add(base + dir + category.getCode() + "/" + n + ".htm");
            }

            for (int i = 0; i < pageUrls.size(); i++) {
                String pageUrl = pageUrls.get(i);
                String html = i == 0 ? firstHtml : fetcher.fetchHtml(pageUrl);
                for (NewsLink link : parser.parseList(html, category, base)) {
                    total++;
                    if (articleRepository.existsByUrl(link.getUrl())) continue;
                    try {
                        pause();
                        String detailHtml = fetcher.fetchHtml(link.getUrl());
                        ParsedNews detail = parser.parseDetail(detailHtml, link.getUrl());
                        saveArticle(link, detail);
                        created++;
                    } catch (DataIntegrityViolationException dup) {
                        // 并发场景下唯一索引兜底，视为已存在
                    } catch (Exception e) {
                        failed++;
                        log.warn("抓取详情失败 {} : {}", link.getUrl(), e.getMessage());
                    }
                }
                pause();
            }
            message = "栏目采集完成：发现 " + total + " 条，新增 " + created + " 条";
            crawlLog.setStatus("SUCCESS");
        } catch (Exception e) {
            message = "栏目采集失败：" + e.getMessage();
            crawlLog.setStatus("FAILED");
            failed++;
            log.error(message, e);
        }
        crawlLog.setEndTime(LocalDateTime.now());
        crawlLog.setTotalFound(total);
        crawlLog.setNewCount(created);
        crawlLog.setFailedCount(failed);
        crawlLog.setMessage(message);
        logRepository.save(crawlLog);

        CrawlResult result = new CrawlResult();
        result.setCategoryCode(category.getCode());
        result.setCategoryName(category.getName());
        result.setTotalFound(total);
        result.setNewCount(created);
        result.setFailedCount(failed);
        result.setSuccess("SUCCESS".equals(crawlLog.getStatus()));
        result.setMessage(message);
        return result;
    }

    @Transactional
    public void saveArticle(NewsLink link, ParsedNews detail) {
        String title = detail.getTitle().isBlank() ? link.getTitle() : detail.getTitle();
        String plain = Jsoup.parse(detail.getContent()).text();
        NewsArticle article = new NewsArticle();
        article.setUrl(link.getUrl());
        article.setTitle(title);
        article.setCategoryCode(link.getCategoryCode());
        article.setCategoryName(link.getCategoryName());
        article.setPublishDate(detail.getPublishDate() != null ? detail.getPublishDate() : link.getPublishDate());
        article.setSummary(detail.getSummary().isBlank() ? TextUtils.truncate(plain, 200) : detail.getSummary());
        article.setContent(detail.getContent());
        article.setCoverImage(detail.getCoverImage().isBlank() ? link.getCoverImage() : detail.getCoverImage());
        article.setSource(detail.getSource());
        article.setAuthor(detail.getAuthor());
        article.setContentHash(TextUtils.sha256(title + plain));

        Set<String> words = new LinkedHashSet<>(detail.getMetaKeywords());
        words.addAll(keywordIndexer.extract(title, article.getSummary(), detail.getContent()));
        article.setKeywords(String.join(",", words));

        NewsArticle saved = articleRepository.save(article);
        keywordIndexer.saveForArticle(saved.getId(), List.copyOf(words));
    }

    private void pause() {
        try {
            if (properties.getRequestDelayMs() > 0) Thread.sleep(properties.getRequestDelayMs());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
