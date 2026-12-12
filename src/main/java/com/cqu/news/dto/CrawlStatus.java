package com.cqu.news.dto;

import com.cqu.news.entity.CrawlLog;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CrawlStatus {
    private boolean running;
    private CrawlLog lastLog;
    private LocalDateTime serverTime;
}
