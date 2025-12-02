package com.haui.repository;

import com.haui.model.KeywordPopularity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KeywordPopularityRepository extends JpaRepository<KeywordPopularity, String> {
    
    @Query("SELECT k FROM KeywordPopularity k ORDER BY k.searchCount DESC")
    List<KeywordPopularity> findTop10ByOrderBySearchCountDesc();
    
    @Query("SELECT k.keyword FROM KeywordPopularity k " +
           "WHERE LOWER(k.keyword) LIKE LOWER(CONCAT(:prefix, '%')) " +
           "ORDER BY k.searchCount DESC")
    List<String> findKeywordsByPrefixOrderByPopularity(@Param("prefix") String prefix);
}
