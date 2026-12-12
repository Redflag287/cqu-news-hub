package com.cqu.news.repository;

import com.cqu.news.entity.ReadingHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReadingHistoryRepository extends JpaRepository<ReadingHistory, Long> {
    Page<ReadingHistory> findByClientIdOrderByViewedAtDesc(String clientId, Pageable pageable);

    List<ReadingHistory> findByClientIdAndNewsId(String clientId, Long newsId);

    /** 找出存在重复记录的 (clientId, newsId) 组合，用于启动时去重。 */
    @Query("SELECT h.clientId, h.newsId FROM ReadingHistory h GROUP BY h.clientId, h.newsId HAVING COUNT(h) > 1")
    List<Object[]> findDuplicateKeys();
}
