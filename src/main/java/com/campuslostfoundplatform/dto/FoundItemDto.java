package com.campuslostfoundplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoundItemDto {
    private Long id;
    private String itemName;
    private String description;
    private String category;
    private LocalDateTime foundTime;
    private String foundLocation;
    private String imageUrl;
    private Boolean isReturned;
    private Double latitude;
    private Double longitude;
    private Long userId;
}