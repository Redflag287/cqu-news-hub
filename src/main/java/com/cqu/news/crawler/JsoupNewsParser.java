package com.cqu.news.crawler;

import com.cqu.news.config.CrawlerProperties;
import com.cqu.news.util.TextUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 针对重庆大学官网 Visual SiteBuilder 模板的解析器。
 * 列表：ul.jl-list1 > li > a.con，日期 .date span，标题 .tit
 * 详情：h1.tit，.info span，正文 #vsb_content .v_news_content
 */
@Component
public class JsoupNewsParser implements NewsParser {

    private static final Pattern ARTICLE_URL = Pattern.compile("/info/\\d+/\\d+\\.htm");
    private static final Pattern TOTAL_PAGES = Pattern.compile("/(\\d+)\\s*页");
    private static final Pattern CREDIT = Pattern.compile("(来源|文字|编辑|摄影|供稿)[：:]\\s*([^，,。；;\\n]{1,30})");

    @Override
    public List<NewsLink> parseList(String html, CrawlerProperties.Category category, String baseUrl) {
        List<NewsLink> result = new ArrayList<>();
        Document doc = Jsoup.parse(html, baseUrl);
        Elements items = doc.select("ul.jl-list1 > li");
        for (Element li : items) {
            Element a = li.selectFirst("a.con[href]");
            if (a == null) continue;
            String href = a.absUrl("href");
            if (href.isBlank()) href = TextUtils.resolve(baseUrl, a.attr("href"));
            // 过滤专题外链，只保留站内可抓详情的新闻
            if (!ARTICLE_URL.matcher(href).find()) continue;

            Element titleEl = a.selectFirst(".tit");
            Element dateEl = a.selectFirst(".date span");
            NewsLink link = new NewsLink();
            link.setUrl(href);
            link.setTitle(TextUtils.clean(titleEl != null ? titleEl.text() : a.attr("title")));
            link.setPublishDate(TextUtils.parseDate(dateEl != null ? dateEl.text() : ""));
            link.setCategoryCode(category.getCode());
            link.setCategoryName(category.getName());
            result.add(link);
        }
        return result;
    }

    @Override
    public int parseTotalPages(String html) {
        Matcher m = TOTAL_PAGES.matcher(html);
        if (m.find()) {
            try { return Integer.parseInt(m.group(1)); } catch (NumberFormatException ignored) { }
        }
        return 1;
    }

    @Override
    public ParsedNews parseDetail(String html, String absoluteUrl) {
        ParsedNews news = new ParsedNews();
        Document doc = Jsoup.parse(html, absoluteUrl);

        Element h1 = doc.selectFirst("h1.tit");
        String title = h1 != null ? h1.text() : meta(doc, "pageTitle");
        news.setTitle(TextUtils.clean(title));

        Element dateEl = doc.selectFirst(".info span");
        news.setPublishDate(TextUtils.parseDate(dateEl != null ? dateEl.text() : ""));

        news.setSummary(TextUtils.truncate(meta(doc, "description"), 300));
        String kw = meta(doc, "keywords");
        if (!kw.isBlank()) {
            for (String s : kw.split("[,，]")) {
                String w = TextUtils.clean(s);
                if (w.length() >= 2 && !TextUtils.isStopWord(w)) news.getMetaKeywords().add(w);
            }
        }

        Element root = doc.selectFirst("#vsb_content .v_news_content");
        if (root == null) root = doc.selectFirst(".v_news_content");
        if (root == null) root = doc.selectFirst(".cont");

        if (root != null) {
            StringBuilder body = new StringBuilder();
            Set<String> seenImages = new HashSet<>();
            for (Element el : root.getAllElements()) {
                String tag = el.tagName();
                if ("img".equals(tag)) {
                    String src = el.absUrl("src");
                    if (src.isBlank()) src = TextUtils.resolve(absoluteUrl, el.attr("vurl"));
                    if (src.isBlank() || !seenImages.add(src)) continue;
                    body.append("<figure><img src=\"").append(escapeAttr(src)).append("\" alt=\"")
                            .append(escapeAttr(TextUtils.clean(el.attr("alt")))).append("\" loading=\"lazy\"></figure>");
                } else if ("p".equals(tag)) {
                    String text = TextUtils.clean(el.text());
                    if (text.isBlank()) continue;
                    body.append("<p>").append(escapeText(text)).append("</p>");
                }
            }
            news.setContent(body.toString());

            String fullText = root.text();
            Matcher cm = CREDIT.matcher(fullText);
            while (cm.find()) {
                String role = cm.group(1);
                String value = TextUtils.clean(cm.group(2));
                if ("来源".equals(role)) news.setSource(value);
                else if ("文字".equals(role)) news.setAuthor(value);
            }
            Element firstImg = root.selectFirst("img[src]");
            if (firstImg != null) {
                String cover = firstImg.absUrl("src");
                if (!cover.isBlank()) news.setCoverImage(cover);
            }
        }
        if (news.getSummary().isBlank()) {
            news.setSummary(TextUtils.truncate(plainText(news.getContent()), 200));
        }
        return news;
    }

    private String meta(Document doc, String name) {
        Element el = doc.selectFirst("meta[name=" + name + "]");
        return el != null ? TextUtils.clean(el.attr("content")) : "";
    }

    private String plainText(String html) {
        return html.isBlank() ? "" : Jsoup.parse(html).text();
    }

    private String escapeText(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String escapeAttr(String s) {
        return escapeText(s).replace("\"", "&quot;");
    }
}
