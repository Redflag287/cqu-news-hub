package com.cqu.news.controller;

import com.cqu.news.dto.*;
import com.cqu.news.service.NewsService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 新闻查询与阅读行为接口。 */
@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {
    private final NewsService newsService;

    @GetMapping
    public ApiResponse<PageResult<NewsSummary>> list(
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size,
            @RequestHeader(value = "X-Client-Id", defaultValue = "anonymous") String clientId) {
        return ApiResponse.ok(newsService.list(category, keyword, page, size, clientId));
    }

    @GetMapping("/{id}")
    public ApiResponse<NewsDetail> detail(@PathVariable Long id,
                                          @RequestHeader(value = "X-Client-Id", defaultValue = "anonymous") String clientId) {
        return ApiResponse.ok(newsService.detail(id, clientId));
    }

    @GetMapping("/{id}/recommend")
    public ApiResponse<List<NewsSummary>> recommend(@PathVariable Long id,
                                                    @RequestParam(defaultValue = "5") @Min(1) @Max(12) int limit,
                                                    @RequestHeader(value = "X-Client-Id", defaultValue = "anonymous") String clientId) {
        return ApiResponse.ok(newsService.recommend(id, limit, clientId));
    }

    @GetMapping("/hot")
    public ApiResponse<List<NewsSummary>> hot(
            @RequestHeader(value = "X-Client-Id", defaultValue = "anonymous") String clientId) {
        return ApiResponse.ok(newsService.hot(clientId));
    }

    @GetMapping("/recent")
    public ApiResponse<List<NewsSummary>> recent(
            @RequestParam(defaultValue = "30") @Min(1) @Max(365) int days,
            @RequestHeader(value = "X-Client-Id", defaultValue = "anonymous") String clientId) {
        return ApiResponse.ok(newsService.recent(days, clientId));
    }

    @GetMapping("/favorites")
    public ApiResponse<PageResult<NewsSummary>> favorites(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size,
            @RequestHeader(value = "X-Client-Id", defaultValue = "anonymous") String clientId) {
        return ApiResponse.ok(newsService.favorites(clientId, page, size));
    }

    @GetMapping("/history")
    public ApiResponse<PageResult<NewsSummary>> history(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size,
            @RequestHeader(value = "X-Client-Id", defaultValue = "anonymous") String clientId) {
        return ApiResponse.ok(newsService.history(clientId, page, size));
    }

    @PostMapping("/{id}/favorite")
    public ApiResponse<Boolean> toggleFavorite(@PathVariable Long id,
                                               @RequestHeader(value = "X-Client-Id", defaultValue = "anonymous") String clientId) {
        return ApiResponse.ok(newsService.toggleFavorite(id, clientId));
    }

    @GetMapping("/suggest")
    public ApiResponse<List<String>> suggest(@RequestParam(defaultValue = "") String q) {
        return ApiResponse.ok(newsService.suggest(q));
    }
}
