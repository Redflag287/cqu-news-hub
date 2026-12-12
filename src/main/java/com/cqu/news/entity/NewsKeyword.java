package com.cqu.news.entity;

import jakarta.persistence.*;
import lombok.Data;

/** 新闻-关键词关联表，一条记录表示某词在某新闻中的权重。 */
@Data
@Entity
@Table(name = "news_keyword", uniqueConstraints = @UniqueConstraint(columnNames = {"news_id", "word"}))
public class NewsKeyword {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "news_id", nullable = false)
    private Long newsId;

    @Column(nullable = false, length = 100)
    private String word;

    private Double weight = 0.0;
}
