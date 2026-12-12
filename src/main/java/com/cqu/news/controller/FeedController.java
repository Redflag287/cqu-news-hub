package com.cqu.news.controller;

import com.cqu.news.service.RssService;
import com.cqu.news.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class FeedController {
    private final RssService rssService;
    private final NewsService newsService;

    @GetMapping(value = "/api/feed/rss.xml", produces = "application/rss+xml;charset=UTF-8")
    public String rss(@RequestHeader(value = "Host", defaultValue = "localhost:8080") String host) {
        return rssService.build("http://" + host + "/");
    }

    @GetMapping("/api/export/news.csv")
    public ResponseEntity<byte[]> export(@RequestParam(defaultValue = "") String category,
                                         @RequestParam(defaultValue = "") String keyword) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cqu-news.csv")
                .body(newsService.exportCsv(category, keyword));
    }
}
