package com.cqu.news.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/** 本地浏览历史，用于“最近读过”与个性化推荐。 */
@Data
@Entity
@Table(name = "reading_history")
public class ReadingHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false, length = 64)
    private String clientId;

    @Column(name = "news_id", nullable = false)
    private Long newsId;

    @Column(name = "viewed_at")
    private LocalDateTime viewedAt;

    @PrePersist
    void stamp() {
        if (this.viewedAt == null) this.viewedAt = LocalDateTime.now();
    }

    /** 再次阅读同一新闻时更新时间戳，使该记录自然排到足迹最前。 */
    public void touch() {
        this.viewedAt = LocalDateTime.now();
    }
}
