package com.cqu.news.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/** 匿名浏览器端的收藏记录，用 clientId 区分设备，无需登录。 */
@Data
@Entity
@Table(name = "favorite", uniqueConstraints = @UniqueConstraint(columnNames = {"client_id", "news_id"}))
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false, length = 64)
    private String clientId;

    @Column(name = "news_id", nullable = false)
    private Long newsId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    void stamp() {
        this.createdAt = LocalDateTime.now();
    }
}
