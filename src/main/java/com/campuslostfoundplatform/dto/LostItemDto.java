package com.campuslostfoundplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LostItemDto {
    private Long id;
    private String itemName;
    private String description;
    private String category;
    private LocalDateTime lostTime;
    private String lostLocation;
    private String imageUrl;
    private Boolean isFound;
    private Double latitude;
    private Double longitude;
    private Long userId;
}