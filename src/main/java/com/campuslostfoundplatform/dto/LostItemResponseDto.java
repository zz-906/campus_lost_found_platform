//package com.campuslostfoundplatform.dto;
//
//import com.campuslostfoundplatform.entity.LostItem;
//import lombok.Data;
//
//import java.time.LocalDateTime;
//
//@Data
//public class LostItemResponseDto {
//    private Long id;
//    private String itemName;
//    private String description;
//    private String category;
//    private LocalDateTime lostTime;
//    private String lostLocation;
//    private String imageUrl;
//    private Boolean isFound;
//    private UserSummaryDto user; // 注意这里用的是UserSummaryDto
//
//    // 添加一个静态工厂方法，方便从Entity转换
//    public static LostItemResponseDto fromEntity(LostItem lostItem) {
//        LostItemResponseDto dto = new LostItemResponseDto();
//        dto.setId(lostItem.getId());
//        dto.setItemName(lostItem.getItemName());
//        dto.setDescription(lostItem.getDescription());
//        dto.setCategory(lostItem.getCategory());
//        dto.setLostTime(lostItem.getLostTime());
//        dto.setLostLocation(lostItem.getLostLocation());
//        dto.setImageUrl(lostItem.getImageUrl());
//        dto.setIsFound(lostItem.getIsFound());
//        if (lostItem.getUser() != null) {
//            dto.setUser(new UserSummaryDto(lostItem.getUser().getId(), lostItem.getUser().getUsername()));
//        }
//        return dto;
//    }
//}


package com.campuslostfoundplatform.dto;

import com.campuslostfoundplatform.entity.LostItem;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LostItemResponseDto {
    private Long id;
    private String itemName;
    private String description;
    private String category;
    private LocalDateTime lostTime;
    private String lostLocation;
    private String imageUrl;
    private Boolean isFound;
    private UserSummaryDto user;

    // === 新增字段开始 ===
    private Double latitude;
    private Double longitude;
    // === 新增字段结束 ===

    /**
     * 静态工厂方法，用于从 LostItem 实体转换到 DTO
     * @param lostItem 数据库实体对象
     * @return 转换后的 DTO 对象
     */
    public static LostItemResponseDto fromEntity(LostItem lostItem) {
        LostItemResponseDto dto = new LostItemResponseDto();
        dto.setId(lostItem.getId());
        dto.setItemName(lostItem.getItemName());
        dto.setDescription(lostItem.getDescription());
        dto.setCategory(lostItem.getCategory());
        dto.setLostTime(lostItem.getLostTime());
        dto.setLostLocation(lostItem.getLostLocation());
        dto.setImageUrl(lostItem.getImageUrl());
        dto.setIsFound(lostItem.getIsFound());

        // === 新增赋值逻辑开始 ===
        dto.setLatitude(lostItem.getLatitude());
        dto.setLongitude(lostItem.getLongitude());
        // === 新增赋值逻辑结束 ===

        if (lostItem.getUser() != null) {
            dto.setUser(new UserSummaryDto(lostItem.getUser().getId(), lostItem.getUser().getUsername()));
        }
        return dto;
    }
}