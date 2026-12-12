package com.cqu.news.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 新闻主表：一条站内新闻对应一行，URL 唯一，保证增量抓取幂等。 */
@Data
@Entity
@Table(name = "news_article", indexes = {
        @Index(name = "idx_news_date", columnList = "publish_date"),
        @Index(name = "idx_news_category", columnList = "category_code")
})
public class NewsArticle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(nullable = false, length = 500, unique = true)
    private String url;

    @Column(name = "category_code", length = 40)
    private String categoryCode;

    @Column(name = "category_name", length = 60)
    private String categoryName;

    @Column(name = "publish_date")
    private LocalDate publishDate;

    @Column(length = 2000)
    private String summary;

    @Lob
    private String content;

    @Column(name = "cover_image", length = 500)
    private String coverImage;

    @Column(length = 200)
    private String source;

    @Column(length = 200)
    private String author;

    @Column(length = 500)
    private String keywords;

    @Column(name = "content_hash", length = 64)
    private String contentHash;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.viewCount == null) this.viewCount = 0;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
