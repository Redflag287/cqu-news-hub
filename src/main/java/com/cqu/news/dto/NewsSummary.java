package com.cqu.news.dto;

import com.cqu.news.entity.NewsArticle;
import lombok.Data;

import java.time.LocalDate;

/** 列表页轻量 DTO：不返回正文，减少传输量。 */
@Data
public class NewsSummary {
    private Long id;
    private String title;
    private String summary;
    private LocalDate publishDate;
    private String categoryCode;
    private String categoryName;
    private String coverImage;
    private String source;
    private Integer viewCount;
    private String keywords;
    private boolean favorited;

    public static NewsSummary from(NewsArticle n, boolean favorited) {
        NewsSummary d = new NewsSummary();
        d.setId(n.getId());
        d.setTitle(n.getTitle());
        d.setSummary(n.getSummary());
        d.setPublishDate(n.getPublishDate());
        d.setCategoryCode(n.getCategoryCode());
        d.setCategoryName(n.getCategoryName());
        d.setCoverImage(n.getCoverImage());
        d.setSource(n.getSource());
        d.setViewCount(n.getViewCount());
        d.setKeywords(n.getKeywords());
        d.setFavorited(favorited);
        return d;
    }
}
