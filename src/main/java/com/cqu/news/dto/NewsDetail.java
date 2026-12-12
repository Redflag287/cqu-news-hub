package com.cqu.news.dto;

import com.cqu.news.entity.NewsArticle;
import lombok.Data;

import java.time.LocalDate;

@Data
public class NewsDetail {
    private Long id;
    private String title;
    private String url;
    private String summary;
    private String content;
    private LocalDate publishDate;
    private String categoryCode;
    private String categoryName;
    private String coverImage;
    private String source;
    private String author;
    private String keywords;
    private Integer viewCount;
    private boolean favorited;

    public static NewsDetail from(NewsArticle n, boolean favorited) {
        NewsDetail d = new NewsDetail();
        d.setId(n.getId());
        d.setTitle(n.getTitle());
        d.setUrl(n.getUrl());
        d.setSummary(n.getSummary());
        d.setContent(n.getContent());
        d.setPublishDate(n.getPublishDate());
        d.setCategoryCode(n.getCategoryCode());
        d.setCategoryName(n.getCategoryName());
        d.setCoverImage(n.getCoverImage());
        d.setSource(n.getSource());
        d.setAuthor(n.getAuthor());
        d.setKeywords(n.getKeywords());
        d.setViewCount(n.getViewCount());
        d.setFavorited(favorited);
        return d;
    }
}
