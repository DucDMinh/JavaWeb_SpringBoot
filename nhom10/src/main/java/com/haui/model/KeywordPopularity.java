package com.haui.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "keyword_popularity")
@Getter
@Setter
public class KeywordPopularity {
    @Id
    private String keyword;
    
    @Column(name = "search_count")
    private Long searchCount = 0L;
    
    @Column(name = "last_searched_at")
    private LocalDateTime lastSearchedAt;
}
