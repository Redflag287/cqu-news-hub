package com.cqu.news.util;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

/** URL、日期、哈希、文本清洗等无状态工具。 */
public final class TextUtils {
    private TextUtils() {}

    private static final Pattern DATE_CN = Pattern.compile("(20\\d{2})[.\\-/年](\\d{1,2})[.\\-/月](\\d{1,2})");
    private static final Set<String> STOP_WORDS = Set.of(
            "重庆大学", "记者", "来源", "文字", "编辑", "审核", "摄影", "供稿", "我校", "学校", "学院",
            "学生", "教师", "教授", "活动", "工作", "会议", "举行", "开展", "召开", "近日",
            "一是", "二是", "三是", "以及", "通过", "进行", "为了", "这个", "那个", "我们", "他们",
            "中国", "重庆", "2026", "2025", "2024", "日期", "新闻", "综合", "焦点", "重大",
            "综合新闻", "焦点新闻", "媒体重大", "重大新闻", "大学"
    );

    /** 将站内相对地址解析为绝对地址。 */
    public static String resolve(String baseUrl, String href) {
        if (href == null || href.isBlank()) return "";
        try {
            String decoded = URLDecoder.decode(href.trim(), StandardCharsets.UTF_8);
            return URI.create(baseUrl).resolve(decoded).normalize().toString();
        } catch (Exception e) {
            return href.trim();
        }
    }

    /** 兼容 2026.11.16 / 2026-11-16 / 2026年11月16日。 */
    public static LocalDate parseDate(String raw) {
        if (raw == null) return null;
        var m = DATE_CN.matcher(raw);
        if (m.find()) {
            try {
                return LocalDate.of(Integer.parseInt(m.group(1)),
                        Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)));
            } catch (Exception ignored) { }
        }
        return null;
    }

    /** 内容指纹：标题 + 正文纯文本，用于识别重复稿件。 */
    public static String sha256(String input) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(input.hashCode());
        }
    }

    public static String clean(String s) {
        return s == null ? "" : s.replaceAll("[\\u00a0\\u3000]", " ")
                .replaceAll("\\s+", " ").trim();
    }

    public static String truncate(String s, int max) {
        String v = clean(s);
        return v.length() <= max ? v : v.substring(0, max) + "…";
    }

    /** 从正文中提取 3~8 个字符的中文/英文词组，过滤停用词，返回按词频降序。 */
    public static Map<String, Integer> termFrequency(String text, int limit) {
        Map<String, Integer> counter = new LinkedHashMap<>();
        if (text == null || text.isBlank()) return counter;
        java.util.regex.Matcher m = Pattern.compile("[\\u4e00-\\u9fa5]{2,8}|[A-Za-z]{3,20}").matcher(text);
        while (m.find()) {
            String word = m.group();
            if (word.length() < 2 || STOP_WORDS.contains(word)) continue;
            counter.merge(word, 1, Integer::sum);
        }
        return counter.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(limit)
                .collect(java.util.stream.Collectors.toMap(
                        Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    public static boolean isStopWord(String word) {
        return STOP_WORDS.contains(word);
    }

    /**
     * 词条有效性：至少含一个汉字或英文字母，排除纯标点/符号/数字以及停用词。
     * 结巴分词可能把相邻标点（如 "”，"）合并成词条，必须在入库前拦截。
     */
    public static boolean isMeaningfulWord(String word) {
        if (word == null) return false;
        String w = clean(word);
        if (w.length() < 2 || w.length() > 12 || isStopWord(w)) return false;
        // 与原分词逻辑一致：含阿拉伯数字的词条不纳入关键词
        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            if (c >= '0' && c <= '9') return false;
        }
        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            if ((c >= '\u4e00' && c <= '\u9fff')
                    || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                return true;
            }
        }
        return false;
    }

    /** 高亮搜索词，返回 HTML 片段（调用方需保证输入已转义）。 */
    public static String highlight(String text, String keyword) {
        if (keyword == null || keyword.isBlank()) return text;
        String escaped = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return escaped.replace("(?i)" + Pattern.quote(keyword),
                "<mark>" + keyword + "</mark>");
    }

    public static String clientId(String raw) {
        if (raw == null || raw.isBlank()) return "anonymous";
        return raw.replaceAll("[^a-zA-Z0-9_-]", "").substring(0, Math.min(64, raw.length()));
    }
}
