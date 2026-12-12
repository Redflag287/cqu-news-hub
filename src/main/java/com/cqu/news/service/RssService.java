package com.cqu.news.service;

import com.cqu.news.entity.NewsArticle;
import com.cqu.news.repository.NewsArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/** 生成 RSS 2.0 订阅源，方便第三方阅读器聚合校内新闻。 */
@Service
@RequiredArgsConstructor
public class RssService {
    private final NewsArticleRepository articleRepository;

    public String build(String siteUrl) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
                .append("<rss version=\"2.0\"><channel>\n")
                .append("<title>重庆大学新闻聚合</title>\n")
                .append("<link>").append(siteUrl).append("</link>\n")
                .append("<description>校内重大新闻自动聚合与订阅</description>\n");
        for (NewsArticle n : articleRepository.findTop60ByOrderByPublishDateDesc()) {
            xml.append("<item>\n")
                    .append("<title>").append(escape(n.getTitle())).append("</title>\n")
                    .append("<link>").append(escape(n.getUrl())).append("</link>\n")
                    .append("<guid isPermaLink=\"false\">").append(n.getId()).append("</guid>\n")
                    .append("<description>").append(escape(n.getSummary())).append("</description>\n")
                    .append("<pubDate>").append(n.getPublishDate() == null ? ""
                            : n.getPublishDate().format(DateTimeFormatter.ISO_DATE)).append("</pubDate>\n")
                    .append("</item>\n");
        }
        return xml.append("</channel></rss>").toString();
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }
}
