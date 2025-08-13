package com.campuslostfoundplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchResultDto {
    private Long id;
    private String type; // "lost" or "found"
    private String itemName;
    private String description;
    private String category;
    private LocalDateTime eventTime;
    private String location;
    private String imageUrl;
    private Long userId;

    // isFound for lost items, isReturned for found items
    private Boolean isResolved;
}