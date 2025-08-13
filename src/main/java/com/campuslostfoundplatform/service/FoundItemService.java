//package com.campuslostfoundplatform.service;
//
//import com.campuslostfoundplatform.entity.FoundItem;
//import com.campuslostfoundplatform.entity.User;
//import com.campuslostfoundplatform.repository.FoundItemRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.access.AccessDeniedException;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.util.List;
//import java.util.Objects;
//import java.util.Optional;
//
//@Service
//public class FoundItemService {
//
//    private final FoundItemRepository foundItemRepository;
//    private final MatchingService matchingService;
//    private final UserService userService;
//    private final FileStorageService fileStorageService;
//
//    @Autowired
//    public FoundItemService(FoundItemRepository foundItemRepository,
//                            MatchingService matchingService,
//                            UserService userService,
//                            FileStorageService fileStorageService) {
//        this.foundItemRepository = foundItemRepository;
//        this.matchingService = matchingService;
//        this.userService = userService;
//        this.fileStorageService = fileStorageService;
//    }
//
//    public FoundItem createFoundItem(FoundItem foundItem, MultipartFile file) {
//        if (file != null && !file.isEmpty()) {
//            String imageUrl = fileStorageService.storeFile(file);
//            foundItem.setImageUrl(imageUrl);
//        }
//        User currentUser = userService.getCurrentAuthenticatedUser();
//        foundItem.setUser(currentUser);
//        FoundItem savedItem = foundItemRepository.save(foundItem);
//        matchingService.matchNewFoundItem(savedItem);
//        return savedItem;
//    }
//
//    private void checkOwnership(Long foundItemId) {
//        User currentUser = userService.getCurrentAuthenticatedUser();
//        if (!currentUser.getRole().equals("ROLE_ADMIN")) {
//            FoundItem item = foundItemRepository.findById(foundItemId)
//                    .orElseThrow(() -> new RuntimeException("Item not found with id: " + foundItemId));
//            if (!Objects.equals(item.getUser().getId(), currentUser.getId())) {
//                throw new AccessDeniedException("User does not have permission to modify this item");
//            }
//        }
//    }
//
//    public Optional<FoundItem> getFoundItemById(Long id) {
//        return foundItemRepository.findById(id);
//    }
//
//    public List<FoundItem> getAllFoundItems() {
//        return foundItemRepository.findByIsReturnedFalse();
//    }
//
//    public Optional<FoundItem> updateFoundItem(Long id, FoundItem foundItemDetails) {
//        checkOwnership(id);
//        return foundItemRepository.findById(id).map(existingItem -> {
//            if (foundItemDetails.getItemName() != null && !foundItemDetails.getItemName().isEmpty()) {
//                existingItem.setItemName(foundItemDetails.getItemName());
//            }
//            if (foundItemDetails.getDescription() != null) {
//                existingItem.setDescription(foundItemDetails.getDescription());
//            }
//            if (foundItemDetails.getCategory() != null && !foundItemDetails.getCategory().isEmpty()) {
//                existingItem.setCategory(foundItemDetails.getCategory());
//            }
//            if (foundItemDetails.getFoundTime() != null) {
//                existingItem.setFoundTime(foundItemDetails.getFoundTime());
//            }
//            if (foundItemDetails.getFoundLocation() != null && !foundItemDetails.getFoundLocation().isEmpty()) {
//                existingItem.setFoundLocation(foundItemDetails.getFoundLocation());
//            }
//            if (foundItemDetails.getImageUrl() != null) {
//                existingItem.setImageUrl(foundItemDetails.getImageUrl());
//            }
//            if (foundItemDetails.getIsReturned() != null) {
//                existingItem.setIsReturned(foundItemDetails.getIsReturned());
//            }
//            // === 新增更新逻辑 ===
//            if (foundItemDetails.getLatitude() != null) {
//                existingItem.setLatitude(foundItemDetails.getLatitude());
//            }
//            if (foundItemDetails.getLongitude() != null) {
//                existingItem.setLongitude(foundItemDetails.getLongitude());
//            }
//            // === 逻辑结束 ===
//            return foundItemRepository.save(existingItem);
//        });
//    }
//
//    public boolean deleteFoundItem(Long id) {
//        checkOwnership(id);
//        if (foundItemRepository.existsById(id)) {
//            foundItemRepository.deleteById(id);
//            return true;
//        }
//        return false;
//    }
//
//    public Optional<FoundItem> markFoundItemAsReturned(Long id) {
//        checkOwnership(id);
//        return foundItemRepository.findById(id).map(item -> {
//            item.setIsReturned(true);
//            return foundItemRepository.save(item);
//        });
//    }
//
//    public List<FoundItem> getFoundItemsByUserId(Long userId) {
//        return foundItemRepository.findByUserId(userId);
//    }
//}

package com.campuslostfoundplatform.service;

import com.campuslostfoundplatform.entity.FoundItem;
import com.campuslostfoundplatform.entity.User;
import com.campuslostfoundplatform.repository.FoundItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // 推荐为更新操作添加事务支持
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class FoundItemService {

    private final FoundItemRepository foundItemRepository;
    private final MatchingService matchingService;
    private final UserService userService;
    private final FileStorageService fileStorageService;

    @Autowired
    public FoundItemService(FoundItemRepository foundItemRepository,
                            MatchingService matchingService,
                            UserService userService,
                            FileStorageService fileStorageService) {
        this.foundItemRepository = foundItemRepository;
        this.matchingService = matchingService;
        this.userService = userService;
        this.fileStorageService = fileStorageService;
    }

    public FoundItem createFoundItem(FoundItem foundItem, MultipartFile file) {
        if (file != null && !file.isEmpty()) {
            String imageUrl = fileStorageService.storeFile(file);
            foundItem.setImageUrl(imageUrl);
        }
        User currentUser = userService.getCurrentAuthenticatedUser();
        foundItem.setUser(currentUser);
        FoundItem savedItem = foundItemRepository.save(foundItem);
        matchingService.matchNewFoundItem(savedItem);
        return savedItem;
    }

    private void checkOwnership(Long foundItemId) {
        User currentUser = userService.getCurrentAuthenticatedUser();
        if (!currentUser.getRole().equals("ROLE_ADMIN")) {
            FoundItem item = foundItemRepository.findById(foundItemId)
                    .orElseThrow(() -> new RuntimeException("Item not found with id: " + foundItemId));
            if (!Objects.equals(item.getUser().getId(), currentUser.getId())) {
                throw new AccessDeniedException("User does not have permission to modify this item");
            }
        }
    }

    public Optional<FoundItem> getFoundItemById(Long id) {
        return foundItemRepository.findById(id);
    }

    public List<FoundItem> getAllFoundItems() {
        return foundItemRepository.findByIsReturnedFalse();
    }

    @Transactional // 添加事务注解，确保数据操作的原子性
    public Optional<FoundItem> updateFoundItem(Long id, FoundItem foundItemDetails) {
        checkOwnership(id);
        return foundItemRepository.findById(id).map(existingItem -> {
            if (foundItemDetails.getItemName() != null && !foundItemDetails.getItemName().isEmpty()) {
                existingItem.setItemName(foundItemDetails.getItemName());
            }
            if (foundItemDetails.getDescription() != null) {
                existingItem.setDescription(foundItemDetails.getDescription());
            }
            if (foundItemDetails.getCategory() != null && !foundItemDetails.getCategory().isEmpty()) {
                existingItem.setCategory(foundItemDetails.getCategory());
            }
            if (foundItemDetails.getFoundTime() != null) {
                existingItem.setFoundTime(foundItemDetails.getFoundTime());
            }
            if (foundItemDetails.getFoundLocation() != null && !foundItemDetails.getFoundLocation().isEmpty()) {
                existingItem.setFoundLocation(foundItemDetails.getFoundLocation());
            }
            if (foundItemDetails.getImageUrl() != null) {
                existingItem.setImageUrl(foundItemDetails.getImageUrl());
            }
            if (foundItemDetails.getIsReturned() != null) {
                existingItem.setIsReturned(foundItemDetails.getIsReturned());
            }
            if (foundItemDetails.getLatitude() != null) {
                existingItem.setLatitude(foundItemDetails.getLatitude());
            }
            if (foundItemDetails.getLongitude() != null) {
                existingItem.setLongitude(foundItemDetails.getLongitude());
            }

            // 先保存更新后的物品
            FoundItem updatedItem = foundItemRepository.save(existingItem);

            // === 新增逻辑：在更新后触发重新匹配 ===
            // 仅当物品仍处于“未归还”状态时才触发匹配
            if (!updatedItem.getIsReturned()) {
                System.out.println("Re-triggering match for updated found item: " + updatedItem.getId());
                matchingService.matchNewFoundItem(updatedItem);
            }
            // === 逻辑结束 ===

            return updatedItem; // 返回更新后的对象
        });
    }

    public boolean deleteFoundItem(Long id) {
        checkOwnership(id);
        if (foundItemRepository.existsById(id)) {
            foundItemRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Optional<FoundItem> markFoundItemAsReturned(Long id) {
        checkOwnership(id);
        return foundItemRepository.findById(id).map(item -> {
            item.setIsReturned(true);
            return foundItemRepository.save(item);
        });
    }

    public List<FoundItem> getFoundItemsByUserId(Long userId) {
        return foundItemRepository.findByUserId(userId);
    }
}