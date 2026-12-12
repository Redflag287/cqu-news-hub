package com.cqu.news.repository;

import com.cqu.news.entity.WordStat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WordStatRepository extends JpaRepository<WordStat, Long> {
    List<WordStat> findTop60ByOrderByFrequencyDesc();
    Optional<WordStat> findByWord(String word);

    List<WordStat> findTop10ByWordStartingWith(String prefix);
}
