package com.cqu.news.repository;

import com.cqu.news.entity.NewsArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface NewsArticleRepository extends JpaRepository<NewsArticle, Long> {

    boolean existsByUrl(String url);

    Optional<NewsArticle> findByUrl(String url);

    /** 分类 + 关键词组合查询；空字符串等价于不过滤。 */
    @Query("""
        SELECT n FROM NewsArticle n
        WHERE (:category IS NULL OR :category = '' OR n.categoryCode = :category)
          AND (:keyword IS NULL OR :keyword = '' OR LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(n.summary) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(n.keywords) LIKE LOWER(CONCAT('%', :keyword, '%')))
        """)
    Page<NewsArticle> search(@Param("category") String category,
                             @Param("keyword") String keyword,
                             Pageable pageable);

    long countByCategoryCode(String categoryCode);

    List<NewsArticle> findTop12ByOrderByViewCountDesc();

    List<NewsArticle> findTop60ByOrderByPublishDateDesc();

    List<NewsArticle> findByPublishDateGreaterThanEqualOrderByPublishDateDesc(LocalDate from);

    @Query("SELECT n.publishDate, COUNT(n) FROM NewsArticle n WHERE n.publishDate >= :from GROUP BY n.publishDate ORDER BY n.publishDate")
    List<Object[]> countGroupByDate(@Param("from") LocalDate from);

    @Query("SELECT SUM(n.viewCount) FROM NewsArticle n")
    Long sumViewCount();

    long countByPublishDateGreaterThanEqual(LocalDate date);

    @Modifying
    @Query("UPDATE NewsArticle n SET n.viewCount = n.viewCount + 1 WHERE n.id = :id")
    void incrementView(@Param("id") Long id);
}
