package com.cqu.news.controller;

import com.cqu.news.crawler.CrawlResult;
import com.cqu.news.crawler.CrawlService;
import com.cqu.news.dto.ApiResponse;
import com.cqu.news.dto.CrawlStatus;
import com.cqu.news.entity.CrawlLog;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crawl")
@RequiredArgsConstructor
public class CrawlController {
    private final CrawlService crawlService;

    @PostMapping("/run")
    public ResponseEntity<ApiResponse<String>> run() {
        if (crawlService.isRunning()) {
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .body(ApiResponse.ok("采集任务已在运行，请稍后再试"));
        }
        crawlService.triggerAsync();
        return ResponseEntity.accepted().body(ApiResponse.ok("采集任务已启动"));
    }

    @GetMapping("/status")
    public ApiResponse<CrawlStatus> status() {
        return ApiResponse.ok(crawlService.status());
    }

    @GetMapping("/logs")
    public ApiResponse<List<CrawlLog>> logs() {
        return ApiResponse.ok(crawlService.recentLogs());
    }
}
