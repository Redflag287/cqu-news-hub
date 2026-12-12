package com.cqu.news.repository;

import com.cqu.news.entity.CrawlLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CrawlLogRepository extends JpaRepository<CrawlLog, Long> {
    List<CrawlLog> findTop20ByOrderByIdDesc();
    List<CrawlLog> findTop1ByOrderByIdDesc();
}
