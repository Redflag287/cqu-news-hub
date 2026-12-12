package com.cqu.news.repository;

import com.cqu.news.entity.NewsKeyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface NewsKeywordRepository extends JpaRepository<NewsKeyword, Long> {
    void deleteByNewsId(Long newsId);

    @Query("""
        SELECT k.newsId FROM NewsKeyword k
        WHERE k.word IN :words AND k.newsId <> :excludeId
        GROUP BY k.newsId ORDER BY COUNT(k.newsId) DESC
        """)
    List<Long> findRelatedNewsIds(@Param("words") Collection<String> words,
                                  @Param("excludeId") Long excludeId);
}
