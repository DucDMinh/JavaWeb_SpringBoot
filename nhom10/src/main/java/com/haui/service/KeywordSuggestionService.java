package com.haui.service;

import com.haui.model.KeywordPopularity;
import com.haui.model.Product;
import com.haui.repository.KeywordPopularityRepository;
import com.haui.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class KeywordSuggestionService {
    
    private final KeywordPopularityRepository keywordRepository;
    private final ProductRepository productRepository;
    
    public KeywordSuggestionService(KeywordPopularityRepository keywordRepository, 
                                   ProductRepository productRepository) {
        this.keywordRepository = keywordRepository;
        this.productRepository = productRepository;
    }
    
    @Transactional
    public void trackSearch(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return;
        }
        
        String normalizedKeyword = keyword.trim().toLowerCase();
        
        KeywordPopularity kp = keywordRepository.findById(normalizedKeyword)
                .orElse(new KeywordPopularity());
        
        kp.setKeyword(normalizedKeyword);
        kp.setSearchCount(kp.getSearchCount() == null ? 1L : kp.getSearchCount() + 1);
        kp.setLastSearchedAt(LocalDateTime.now());
        
        keywordRepository.save(kp);
    }
    
    public List<String> getDefaultSuggestions() {
        List<Product> topProducts = productRepository.findTop10ByOrderBySoldDesc();
        
        return topProducts.stream()
                .map(Product::getName)
                .limit(10)
                .collect(Collectors.toList());
    }
    
    public List<String> getSuggestions(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getDefaultSuggestions();
        }
        
        String normalizedQuery = query.trim().toLowerCase();
        
        Set<String> suggestions = new LinkedHashSet<>();
        
        // 1. Prefix match from keyword popularity (most weight)
        List<String> prefixMatches = keywordRepository
                .findKeywordsByPrefixOrderByPopularity(normalizedQuery);
        suggestions.addAll(prefixMatches.stream().limit(5).collect(Collectors.toList()));
        
        // 2. Fuzzy match from product names (if needed)
        if (suggestions.size() < 10) {
            List<Product> allProducts = productRepository.findAll();
            List<String> fuzzyMatches = allProducts.stream()
                    .filter(p -> calculateSimilarity(normalizedQuery, p.getName().toLowerCase()) > 0.5)
                    .sorted((p1, p2) -> Double.compare(
                            calculateSimilarity(normalizedQuery, p2.getName().toLowerCase()),
                            calculateSimilarity(normalizedQuery, p1.getName().toLowerCase())
                    ))
                    .map(Product::getName)
                    .limit(10 - suggestions.size())
                    .collect(Collectors.toList());
            
            suggestions.addAll(fuzzyMatches);
        }
        
        // 3. If still not enough, add popular searches
        if (suggestions.size() < 10) {
            List<String> popular = keywordRepository.findTop10ByOrderBySearchCountDesc()
                    .stream()
                    .map(KeywordPopularity::getKeyword)
                    .filter(k -> !suggestions.contains(k.toLowerCase()))
                    .limit(10 - suggestions.size())
                    .collect(Collectors.toList());
            
            suggestions.addAll(popular);
        }
        
        return new ArrayList<>(suggestions).stream().limit(10).collect(Collectors.toList());
    }
    
    private double calculateSimilarity(String query, String target) {
        if (target.contains(query)) {
            return 0.9;
        }
        
        int distance = levenshteinDistance(query, target);
        int maxLen = Math.max(query.length(), target.length());
        
        if (maxLen == 0) return 1.0;
        
        return 1.0 - ((double) distance / maxLen);
    }
    
    private int levenshteinDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        
        for (int i = 0; i <= a.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= b.length(); j++) {
            dp[0][j] = j;
        }
        
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(
                        dp[i - 1][j] + 1,
                        dp[i][j - 1] + 1),
                        dp[i - 1][j - 1] + cost
                );
            }
        }
        
        return dp[a.length()][b.length()];
    }
}
