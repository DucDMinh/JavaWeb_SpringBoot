package com.haui.controller.client;

import com.haui.service.KeywordSuggestionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchSuggestionController {
    
    private final KeywordSuggestionService keywordSuggestionService;
    
    public SearchSuggestionController(KeywordSuggestionService keywordSuggestionService) {
        this.keywordSuggestionService = keywordSuggestionService;
    }
    
    @GetMapping("/suggestions")
    public ResponseEntity<List<String>> getSuggestions(
            @RequestParam(required = false, defaultValue = "") String query) {
        
        List<String> suggestions = keywordSuggestionService.getSuggestions(query);
        return ResponseEntity.ok(suggestions);
    }
}
