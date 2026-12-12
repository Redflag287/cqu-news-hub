package com.cqu.news.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/** 每次采集任务的执行结果，便于在管理面板观察历史。 */
@Data
@Entity
@Table(name = "crawl_log")
public class CrawlLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "category_code", length = 40)
    private String categoryCode;

    @Column(name = "category_name", length = 60)
    private String categoryName;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "total_found")
    private Integer totalFound = 0;

    @Column(name = "new_count")
    private Integer newCount = 0;

    @Column(name = "updated_count")
    private Integer updatedCount = 0;

    @Column(name = "failed_count")
    private Integer failedCount = 0;

    @Column(length = 20)
    private String status;

    @Lob
    private String message;
}
