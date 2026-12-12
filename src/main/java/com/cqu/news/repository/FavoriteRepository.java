package com.cqu.news.repository;

import com.cqu.news.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    boolean existsByClientIdAndNewsId(String clientId, Long newsId);
    void deleteByClientIdAndNewsId(String clientId, Long newsId);
    List<Favorite> findByClientIdOrderByIdDesc(String clientId);
    long countByNewsId(Long newsId);
}
