package com.cqu.news.service;

import com.cqu.news.dto.*;
import com.cqu.news.entity.Favorite;
import com.cqu.news.entity.NewsArticle;
import com.cqu.news.entity.ReadingHistory;
import com.cqu.news.repository.*;
import com.cqu.news.util.TextUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/** 新闻查询、阅读行为与导出服务。 */
@Service
@RequiredArgsConstructor
public class NewsService {
    private final NewsArticleRepository articleRepository;
    private final FavoriteRepository favoriteRepository;
    private final ReadingHistoryRepository historyRepository;
    private final NewsKeywordRepository newsKeywordRepository;
    private final WordStatRepository wordStatRepository;

    private Set<Long> favoriteIds(String clientId) {
        return favoriteRepository.findByClientIdOrderByIdDesc(clientId).stream()
                .map(Favorite::getNewsId).collect(Collectors.toSet());
    }

    public PageResult<NewsSummary> list(String category, String keyword, int page, int size, String clientId) {
        int p = Math.max(page, 0);
        int s = Math.min(Math.max(size, 1), 50);
        Page<NewsArticle> result = articleRepository.search(
                TextUtils.clean(category), TextUtils.clean(keyword),
                PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "publishDate", "id")));
        Set<Long> favs = favoriteIds(clientId);
        return new PageResult<>(
                result.getContent().stream().map(n -> NewsSummary.from(n, favs.contains(n.getId()))).toList(),
                result.getTotalElements(), p, s, result.getTotalPages());
    }

    @Transactional
    public NewsDetail detail(Long id, String clientId) {
        NewsArticle article = articleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("新闻不存在: " + id));
        articleRepository.incrementView(id);
        article.setViewCount((article.getViewCount() == null ? 0 : article.getViewCount()) + 1);

        // 同一新闻再次阅读只更新时间，使足迹去重置顶，而不是追加重复记录
        List<ReadingHistory> history = historyRepository.findByClientIdAndNewsId(clientId, id);
        if (history.isEmpty()) {
            ReadingHistory record = new ReadingHistory();
            record.setNewsId(id);
            record.setClientId(clientId);
            historyRepository.save(record);
        } else {
            ReadingHistory latest = history.stream()
                    .max(Comparator.comparing(h -> h.getViewedAt() == null
                            ? java.time.LocalDateTime.MIN : h.getViewedAt()))
                    .orElse(history.get(0));
            latest.touch();
            historyRepository.save(latest);
            // 清理历史遗留的重复记录，只保留最新一条
            if (history.size() > 1) {
                List<Long> duplicateIds = history.stream()
                        .filter(h -> !h.getId().equals(latest.getId()))
                        .map(ReadingHistory::getId).toList();
                historyRepository.deleteAllById(duplicateIds);
            }
        }

        return NewsDetail.from(article, favoriteRepository.existsByClientIdAndNewsId(clientId, id));
    }

    /** 启动时清理历史遗留的重复足迹，每个 (浏览器, 新闻) 只保留最新一条。 */
    @Transactional
    @org.springframework.context.event.EventListener(org.springframework.boot.context.event.ApplicationReadyEvent.class)
    public void deduplicateHistory() {
        List<Object[]> keys = historyRepository.findDuplicateKeys();
        if (keys.isEmpty()) return;
        int removed = 0;
        for (Object[] key : keys) {
            String cid = String.valueOf(key[0]);
            Long nid = Long.valueOf(String.valueOf(key[1]));
            List<ReadingHistory> rows = historyRepository.findByClientIdAndNewsId(cid, nid);
            ReadingHistory keep = rows.stream()
                    .max(Comparator.comparing(h -> h.getViewedAt() == null
                            ? java.time.LocalDateTime.MIN : h.getViewedAt()))
                    .orElse(rows.get(0));
            List<Long> dupIds = rows.stream()
                    .filter(h -> !h.getId().equals(keep.getId()))
                    .map(ReadingHistory::getId).toList();
            if (!dupIds.isEmpty()) {
                historyRepository.deleteAllById(dupIds);
                removed += dupIds.size();
            }
        }
        if (removed > 0) System.out.println("[足迹清理] 删除重复记录 " + removed + " 条");
    }

    public List<NewsSummary> hot(String clientId) {
        Set<Long> favs = favoriteIds(clientId);
        return articleRepository.findTop12ByOrderByViewCountDesc().stream()
                .map(n -> NewsSummary.from(n, favs.contains(n.getId()))).toList();
    }

    /** 基于关键词重合度的轻量推荐；不足时按同类最新稿补齐。 */
    public List<NewsSummary> recommend(Long id, int limit, String clientId) {
        NewsArticle current = articleRepository.findById(id).orElse(null);
        if (current == null) return List.of();
        List<String> words = Arrays.stream(current.getKeywords() == null ? new String[0]
                        : current.getKeywords().split(","))
                .map(String::trim).filter(w -> !w.isBlank()).limit(20).toList();
        List<Long> ids = words.isEmpty() ? List.of()
                : newsKeywordRepository.findRelatedNewsIds(words, id).stream().limit(limit).toList();
        List<NewsArticle> picked = new ArrayList<>();
        for (Long nid : ids) articleRepository.findById(nid).ifPresent(picked::add);
        if (picked.size() < limit) {
            for (NewsArticle n : articleRepository.findTop60ByOrderByPublishDateDesc()) {
                if (picked.size() >= limit) break;
                if (n.getId().equals(id) || picked.stream().anyMatch(x -> x.getId().equals(n.getId()))) continue;
                if (Objects.equals(n.getCategoryCode(), current.getCategoryCode())) picked.add(n);
            }
        }
        Set<Long> favs = favoriteIds(clientId);
        return picked.stream().limit(limit)
                .map(n -> NewsSummary.from(n, favs.contains(n.getId()))).toList();
    }

    public PageResult<NewsSummary> favorites(String clientId, int page, int size) {
        List<Long> ids = favoriteRepository.findByClientIdOrderByIdDesc(clientId).stream()
                .map(Favorite::getNewsId).toList();
        int p = Math.max(page, 0), s = Math.min(Math.max(size, 1), 50);
        int from = Math.min(p * s, ids.size());
        int to = Math.min(from + s, ids.size());
        List<NewsSummary> content = new ArrayList<>();
        for (Long id : ids.subList(from, to)) {
            articleRepository.findById(id).ifPresent(n -> content.add(NewsSummary.from(n, true)));
        }
        return new PageResult<>(content, ids.size(), p, s, (ids.size() + s - 1) / s);
    }

    public PageResult<NewsSummary> history(String clientId, int page, int size) {
        int p = Math.max(page, 0), s = Math.min(Math.max(size, 1), 50);
        Page<ReadingHistory> pageData = historyRepository.findByClientIdOrderByViewedAtDesc(
                clientId, PageRequest.of(p, s));
        Set<Long> favs = favoriteIds(clientId);
        List<NewsSummary> content = new ArrayList<>();
        for (ReadingHistory h : pageData.getContent()) {
            articleRepository.findById(h.getNewsId())
                    .ifPresent(n -> content.add(NewsSummary.from(n, favs.contains(n.getId()))));
        }
        return new PageResult<>(content, pageData.getTotalElements(), p, s, pageData.getTotalPages());
    }

    @Transactional
    public boolean toggleFavorite(Long id, String clientId) {
        if (favoriteRepository.existsByClientIdAndNewsId(clientId, id)) {
            favoriteRepository.deleteByClientIdAndNewsId(clientId, id);
            return false;
        }
        Favorite fav = new Favorite();
        fav.setNewsId(id);
        fav.setClientId(clientId);
        favoriteRepository.save(fav);
        return true;
    }

    public List<NewsSummary> recent(int days, String clientId) {
        int d = Math.min(Math.max(days, 1), 365);
        Set<Long> favs = favoriteIds(clientId);
        return articleRepository.findByPublishDateGreaterThanEqualOrderByPublishDateDesc(
                        LocalDate.now().minusDays(d)).stream()
                .limit(100).map(n -> NewsSummary.from(n, favs.contains(n.getId()))).toList();
    }

    public List<String> suggest(String q) {
        String prefix = TextUtils.clean(q);
        if (prefix.isBlank()) return List.of();
        return wordStatRepository.findTop10ByWordStartingWith(prefix).stream()
                .map(w -> w.getWord()).toList();
    }

    /** 导出 CSV，带 UTF-8 BOM 以便 Excel 直接打开中文不乱码。 */
    public byte[] exportCsv(String category, String keyword) {
        Page<NewsArticle> data = articleRepository.search(TextUtils.clean(category),
                TextUtils.clean(keyword), PageRequest.of(0, 5000, Sort.by(Sort.Direction.DESC, "publishDate")));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(0xEF); out.write(0xBB); out.write(0xBF);
        try (PrintWriter writer = new PrintWriter(out, true, StandardCharsets.UTF_8)) {
            writer.println("标题,日期,栏目,来源,链接,摘要");
            for (NewsArticle n : data.getContent()) {
                writer.println(csv(n.getTitle()) + "," + csv(String.valueOf(n.getPublishDate())) + ","
                        + csv(n.getCategoryName()) + "," + csv(n.getSource()) + ","
                        + csv(n.getUrl()) + "," + csv(n.getSummary()));
            }
        }
        return out.toByteArray();
    }

    private String csv(String v) {
        return "\"" + (v == null ? "" : v.replace("\"", "\"\"").replace("\n", " ")) + "\"";
    }
}
