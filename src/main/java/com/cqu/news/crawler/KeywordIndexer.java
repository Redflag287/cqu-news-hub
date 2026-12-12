package com.cqu.news.crawler;

import com.huaban.analysis.jieba.JiebaSegmenter;
import com.cqu.news.entity.NewsKeyword;
import com.cqu.news.entity.WordStat;
import com.cqu.news.repository.NewsKeywordRepository;
import com.cqu.news.repository.WordStatRepository;
import com.cqu.news.event.CrawlCompletedEvent;
import com.cqu.news.util.TextUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 关键词索引器：使用结巴分词抽取词条，维护新闻-词关联与全局词频。
 * 通过监听 CrawlCompletedEvent 实现观察者模式，采集器不直接依赖索引逻辑。
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class KeywordIndexer {
    private final NewsKeywordRepository newsKeywordRepository;
    private final WordStatRepository wordStatRepository;
    private final JiebaSegmenter segmenter = new JiebaSegmenter();

    /** 从标题+摘要+正文抽取 topN 关键词。 */
    public List<String> extract(String title, String summary, String contentHtml) {
        String text = title + "。" + summary + "。" + org.jsoup.Jsoup.parse(contentHtml).text();
        Map<String, Integer> freq = new LinkedHashMap<>();
        for (String word : segmenter.sentenceProcess(TextUtils.truncate(text, 4000))) {
            String w = TextUtils.clean(word);
            if (!TextUtils.isMeaningfulWord(w)) continue;
            freq.merge(w, 1, Integer::sum);
        }
        return freq.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(12).map(Map.Entry::getKey).toList();
    }

    public void saveForArticle(Long newsId, List<String> words) {
        for (String word : words) {
            NewsKeyword nk = new NewsKeyword();
            nk.setNewsId(newsId);
            nk.setWord(word);
            nk.setWeight(1.0);
            newsKeywordRepository.save(nk);
        }
    }

    /**
     * 采集完成后重建全局词频表，供热词 Top 榜展示。
     * 同时清理历史数据中混入的纯标点等无效词条。
     */
    @EventListener(CrawlCompletedEvent.class)
    @Transactional
    public void rebuild() {
        List<NewsKeyword> keywords = newsKeywordRepository.findAll();
        List<Long> invalidIds = keywords.stream()
                .filter(nk -> !TextUtils.isMeaningfulWord(nk.getWord()))
                .map(NewsKeyword::getId)
                .toList();
        if (!invalidIds.isEmpty()) {
            log.info("清理无效关键词 {} 条: {}", invalidIds.size(),
                    keywords.stream().filter(nk -> !TextUtils.isMeaningfulWord(nk.getWord()))
                            .map(NewsKeyword::getWord).distinct().limit(20).toList());
            newsKeywordRepository.deleteAllById(invalidIds);
            newsKeywordRepository.flush();
        }
        Map<String, Integer> counter = new HashMap<>();
        keywords.stream()
                .filter(nk -> TextUtils.isMeaningfulWord(nk.getWord()))
                .forEach(nk -> counter.merge(nk.getWord(), 1, Integer::sum));
        wordStatRepository.deleteAll();
        // 强制先执行删除，否则 Hibernate 会把 INSERT 排在 DELETE 之前，触发唯一索引冲突
        wordStatRepository.flush();
        counter.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(60)
                .forEach(e -> {
                    WordStat stat = new WordStat();
                    stat.setWord(e.getKey());
                    stat.setFrequency(e.getValue());
                    wordStatRepository.save(stat);
                });
    }
}
