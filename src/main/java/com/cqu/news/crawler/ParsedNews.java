package com.cqu.news.crawler;

import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** 详情页解析结果。 */
@Data
public class ParsedNews {
    private String title = "";
    private LocalDate publishDate;
    private String summary = "";
    private String content = "";
    private String source = "";
    private String author = "";
    private String coverImage = "";
    private List<String> metaKeywords = new ArrayList<>();
}
