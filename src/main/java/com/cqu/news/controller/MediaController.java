package com.cqu.news.controller;

import com.cqu.news.crawler.NewsFetcher;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Locale;

/**
 * 图片代理：解决浏览器直连校方 CDN 可能存在的防盗链/混合内容问题。
 * 安全约束：仅允许 cqu.edu.cn 域名，防止被用作 SSRF 跳板。
 */
@RestController
@RequiredArgsConstructor
public class MediaController {
    private final NewsFetcher fetcher;

    @GetMapping("/api/media/image")
    public ResponseEntity<byte[]> image(@RequestParam String url) {
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            String scheme = uri.getScheme();
            if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) {
                return ResponseEntity.badRequest().build();
            }
            if (host == null || (!host.equalsIgnoreCase("www.cqu.edu.cn")
                    && !host.toLowerCase(Locale.ROOT).endsWith(".cqu.edu.cn"))) {
                return ResponseEntity.badRequest().build();
            }
            byte[] bytes = fetcher.fetchBytes(url);
            if (bytes.length == 0) return ResponseEntity.notFound().build();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                    .contentType(detectType(url))
                    .body(bytes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    private MediaType detectType(String url) {
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.contains(".png")) return MediaType.IMAGE_PNG;
        if (lower.contains(".gif")) return MediaType.IMAGE_GIF;
        if (lower.contains(".webp")) return MediaType.parseMediaType("image/webp");
        return MediaType.IMAGE_JPEG;
    }
}
