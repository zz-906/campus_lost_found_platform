package com.campuslostfoundplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchDto {
    private Long id;

    // Lost Item Info
    private Long lostItemId;
    private String lostItemName;
    private String lostItemCategory;
    private String lostItemLostLocation;
    private Long lostItemUserId;

    // Found Item Info
    private Long foundItemId;
    private String foundItemName;
    private String foundItemCategory;
    private String foundItemFoundLocation;
    private Long foundItemUserId;

    private Double matchScore;
    private String matchReason;
    private LocalDateTime matchTime;
    private Boolean isNotified;
}