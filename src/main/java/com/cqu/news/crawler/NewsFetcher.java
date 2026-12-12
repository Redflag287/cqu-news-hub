package com.cqu.news.crawler;

import com.cqu.news.config.CrawlerProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** 统一 HTTP 抓取入口：集中设置 UA、超时与编码，便于后续加代理/重试/缓存。 */
@Component
public class NewsFetcher {
    private final RestTemplate restTemplate;

    public NewsFetcher(RestTemplateBuilder builder, CrawlerProperties properties) {
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofMillis(properties.getConnectTimeoutMs()))
                .setReadTimeout(Duration.ofMillis(properties.getConnectTimeoutMs()))
                .defaultHeader(HttpHeaders.USER_AGENT, properties.getUserAgent())
                .build();
    }

    public String fetchHtml(String url) {
        byte[] bytes = restTemplate.getForObject(url, byte[].class);
        if (bytes == null) return "";
        String html = new String(bytes, StandardCharsets.UTF_8);
        return html.replaceFirst("^\uFEFF", "");
    }

    public byte[] fetchBytes(String url) {
        byte[] bytes = restTemplate.getForObject(url, byte[].class);
        return bytes == null ? new byte[0] : bytes;
    }
}
