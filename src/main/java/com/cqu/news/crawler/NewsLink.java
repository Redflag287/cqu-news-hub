package com.cqu.news.crawler;

import lombok.Data;

import java.time.LocalDate;

/** 列表页抽取出的新闻链接（尚未抓取详情）。 */
@Data
public class NewsLink {
    private String url;
    private String title;
    private LocalDate publishDate;
    private String summary;
    private String coverImage;
    private String categoryCode;
    private String categoryName;
}
