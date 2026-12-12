package com.cqu.news.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/** 全局词频统计表，供词云使用。 */
@Data
@Entity
@Table(name = "word_stat")
public class WordStat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String word;

    @Column(nullable = false)
    private Integer frequency = 0;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    void stamp() {
        this.updatedAt = LocalDateTime.now();
    }
}
