//package com.campuslostfoundplatform.dto;
//
//import com.campuslostfoundplatform.entity.FoundItem;
//import lombok.Data;
//
//import java.time.LocalDateTime;
//
//@Data
//public class FoundItemResponseDto {
//    private Long id;
//    private String itemName;
//    private String description;
//    private String category;
//    private LocalDateTime foundTime;
//    private String foundLocation;
//    private String imageUrl;
//    private Boolean isReturned;
//    private UserSummaryDto user; // 使用只包含基本信息的用户DTO
//
//    /**
//     * 一个静态工厂方法，方便从 FoundItem 实体类转换到 DTO
//     * @param foundItem 数据库实体对象
//     * @return 转换后的DTO对象
//     */
//    public static FoundItemResponseDto fromEntity(FoundItem foundItem) {
//        FoundItemResponseDto dto = new FoundItemResponseDto();
//        dto.setId(foundItem.getId());
//        dto.setItemName(foundItem.getItemName());
//        dto.setDescription(foundItem.getDescription());
//        dto.setCategory(foundItem.getCategory());
//        dto.setFoundTime(foundItem.getFoundTime());
//        dto.setFoundLocation(foundItem.getFoundLocation());
//        dto.setImageUrl(foundItem.getImageUrl());
//        dto.setIsReturned(foundItem.getIsReturned());
//        if (foundItem.getUser() != null) {
//            // 这里我们只提取并设置前端需要的基础用户信息，避免懒加载问题
//            dto.setUser(new UserSummaryDto(foundItem.getUser().getId(), foundItem.getUser().getUsername()));
//        }
//        return dto;
//    }
//}

package com.campuslostfoundplatform.dto;

import com.campuslostfoundplatform.entity.FoundItem;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FoundItemResponseDto {
    private Long id;
    private String itemName;
    private String description;
    private String category;
    private LocalDateTime foundTime;
    private String foundLocation;
    private String imageUrl;
    private Boolean isReturned;
    private UserSummaryDto user;

    // === 新增字段开始 ===
    private Double latitude;
    private Double longitude;
    // === 新增字段结束 ===

    /**
     * 一个静态工厂方法，方便从 FoundItem 实体类转换到 DTO
     * @param foundItem 数据库实体对象
     * @return 转换后的DTO对象
     */
    public static FoundItemResponseDto fromEntity(FoundItem foundItem) {
        FoundItemResponseDto dto = new FoundItemResponseDto();
        dto.setId(foundItem.getId());
        dto.setItemName(foundItem.getItemName());
        dto.setDescription(foundItem.getDescription());
        dto.setCategory(foundItem.getCategory());
        dto.setFoundTime(foundItem.getFoundTime());
        dto.setFoundLocation(foundItem.getFoundLocation());
        dto.setImageUrl(foundItem.getImageUrl());
        dto.setIsReturned(foundItem.getIsReturned());

        // === 新增赋值逻辑开始 ===
        dto.setLatitude(foundItem.getLatitude());
        dto.setLongitude(foundItem.getLongitude());
        // === 新增赋值逻辑结束 ===

        if (foundItem.getUser() != null) {
            dto.setUser(new UserSummaryDto(foundItem.getUser().getId(), foundItem.getUser().getUsername()));
        }
        return dto;
    }
}
