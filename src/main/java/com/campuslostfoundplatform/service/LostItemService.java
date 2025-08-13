//package com.campuslostfoundplatform.service;
//
//import com.campuslostfoundplatform.entity.LostItem;
//import com.campuslostfoundplatform.entity.User;
//import com.campuslostfoundplatform.repository.LostItemRepository;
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
//public class LostItemService {
//
//    private final LostItemRepository lostItemRepository;
//    private final MatchingService matchingService;
//    private final UserService userService;
//    private final FileStorageService fileStorageService;
//
//    @Autowired
//    public LostItemService(LostItemRepository lostItemRepository,
//                           MatchingService matchingService,
//                           UserService userService,
//                           FileStorageService fileStorageService) {
//        this.lostItemRepository = lostItemRepository;
//        this.matchingService = matchingService;
//        this.userService = userService;
//        this.fileStorageService = fileStorageService;
//    }
//
//    public LostItem createLostItem(LostItem lostItem, MultipartFile file) {
//        if (file != null && !file.isEmpty()) {
//            String imageUrl = fileStorageService.storeFile(file);
//            lostItem.setImageUrl(imageUrl);
//        }
//
//        User currentUser = userService.getCurrentAuthenticatedUser();
//        lostItem.setUser(currentUser);
//
//        LostItem savedLostItem = lostItemRepository.save(lostItem);
//        matchingService.matchNewLostItem(savedLostItem);
//        return savedLostItem;
//    }
//
//    private void checkOwnership(Long lostItemId) {
//        User currentUser = userService.getCurrentAuthenticatedUser();
//        if (!currentUser.getRole().equals("ROLE_ADMIN")) {
//            LostItem item = lostItemRepository.findById(lostItemId)
//                    .orElseThrow(() -> new RuntimeException("Item not found with id: " + lostItemId));
//            if (!Objects.equals(item.getUser().getId(), currentUser.getId())) {
//                throw new AccessDeniedException("User does not have permission to modify this item");
//            }
//        }
//    }
//
//    public Optional<LostItem> getLostItemById(Long id) {
//        return lostItemRepository.findById(id);
//    }
//
//    public List<LostItem> getAllLostItems() {
//        return lostItemRepository.findByIsFoundFalse();
//    }
//
//    public Optional<LostItem> updateLostItem(Long id, LostItem lostItemDetails) {
//        checkOwnership(id);
//        return lostItemRepository.findById(id).map(existingItem -> {
//            if (lostItemDetails.getItemName() != null && !lostItemDetails.getItemName().isEmpty()) {
//                existingItem.setItemName(lostItemDetails.getItemName());
//            }
//            if (lostItemDetails.getDescription() != null) {
//                existingItem.setDescription(lostItemDetails.getDescription());
//            }
//            if (lostItemDetails.getCategory() != null && !lostItemDetails.getCategory().isEmpty()) {
//                existingItem.setCategory(lostItemDetails.getCategory());
//            }
//            if (lostItemDetails.getLostTime() != null) {
//                existingItem.setLostTime(lostItemDetails.getLostTime());
//            }
//            if (lostItemDetails.getLostLocation() != null && !lostItemDetails.getLostLocation().isEmpty()) {
//                existingItem.setLostLocation(lostItemDetails.getLostLocation());
//            }
//            if (lostItemDetails.getImageUrl() != null) {
//                existingItem.setImageUrl(lostItemDetails.getImageUrl());
//            }
//            if (lostItemDetails.getIsFound() != null) {
//                existingItem.setIsFound(lostItemDetails.getIsFound());
//            }
//            // === 新增更新逻辑 ===
//            if (lostItemDetails.getLatitude() != null) {
//                existingItem.setLatitude(lostItemDetails.getLatitude());
//            }
//            if (lostItemDetails.getLongitude() != null) {
//                existingItem.setLongitude(lostItemDetails.getLongitude());
//            }
//            // === 逻辑结束 ===
//            return lostItemRepository.save(existingItem);
//        });
//    }
//
//    public boolean deleteLostItem(Long id) {
//        checkOwnership(id);
//        if (lostItemRepository.existsById(id)) {
//            lostItemRepository.deleteById(id);
//            return true;
//        }
//        return false;
//    }
//
//    public Optional<LostItem> markLostItemAsFound(Long id) {
//        checkOwnership(id);
//        return lostItemRepository.findById(id).map(item -> {
//            item.setIsFound(true);
//            return lostItemRepository.save(item);
//        });
//    }
//
//    public List<LostItem> getLostItemsByUserId(Long userId) {
//        return lostItemRepository.findByUserId(userId);
//    }
//}

package com.campuslostfoundplatform.service;

import com.campuslostfoundplatform.entity.LostItem;
import com.campuslostfoundplatform.entity.User;
import com.campuslostfoundplatform.repository.LostItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // 推荐为更新操作添加事务支持
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class LostItemService {

    private final LostItemRepository lostItemRepository;
    private final MatchingService matchingService;
    private final UserService userService;
    private final FileStorageService fileStorageService;

    @Autowired
    public LostItemService(LostItemRepository lostItemRepository,
                           MatchingService matchingService,
                           UserService userService,
                           FileStorageService fileStorageService) {
        this.lostItemRepository = lostItemRepository;
        this.matchingService = matchingService;
        this.userService = userService;
        this.fileStorageService = fileStorageService;
    }

    public LostItem createLostItem(LostItem lostItem, MultipartFile file) {
        if (file != null && !file.isEmpty()) {
            String imageUrl = fileStorageService.storeFile(file);
            lostItem.setImageUrl(imageUrl);
        }

        User currentUser = userService.getCurrentAuthenticatedUser();
        lostItem.setUser(currentUser);

        LostItem savedLostItem = lostItemRepository.save(lostItem);
        matchingService.matchNewLostItem(savedLostItem);
        return savedLostItem;
    }

    private void checkOwnership(Long lostItemId) {
        User currentUser = userService.getCurrentAuthenticatedUser();
        if (!currentUser.getRole().equals("ROLE_ADMIN")) {
            LostItem item = lostItemRepository.findById(lostItemId)
                    .orElseThrow(() -> new RuntimeException("Item not found with id: " + lostItemId));
            if (!Objects.equals(item.getUser().getId(), currentUser.getId())) {
                throw new AccessDeniedException("User does not have permission to modify this item");
            }
        }
    }

    public Optional<LostItem> getLostItemById(Long id) {
        return lostItemRepository.findById(id);
    }

    public List<LostItem> getAllLostItems() {
        return lostItemRepository.findByIsFoundFalse();
    }

    @Transactional // 添加事务注解，确保数据操作的原子性
    public Optional<LostItem> updateLostItem(Long id, LostItem lostItemDetails) {
        checkOwnership(id);
        return lostItemRepository.findById(id).map(existingItem -> {
            if (lostItemDetails.getItemName() != null && !lostItemDetails.getItemName().isEmpty()) {
                existingItem.setItemName(lostItemDetails.getItemName());
            }
            if (lostItemDetails.getDescription() != null) {
                existingItem.setDescription(lostItemDetails.getDescription());
            }
            if (lostItemDetails.getCategory() != null && !lostItemDetails.getCategory().isEmpty()) {
                existingItem.setCategory(lostItemDetails.getCategory());
            }
            if (lostItemDetails.getLostTime() != null) {
                existingItem.setLostTime(lostItemDetails.getLostTime());
            }
            if (lostItemDetails.getLostLocation() != null && !lostItemDetails.getLostLocation().isEmpty()) {
                existingItem.setLostLocation(lostItemDetails.getLostLocation());
            }
            if (lostItemDetails.getImageUrl() != null) {
                existingItem.setImageUrl(lostItemDetails.getImageUrl());
            }
            if (lostItemDetails.getIsFound() != null) {
                existingItem.setIsFound(lostItemDetails.getIsFound());
            }
            if (lostItemDetails.getLatitude() != null) {
                existingItem.setLatitude(lostItemDetails.getLatitude());
            }
            if (lostItemDetails.getLongitude() != null) {
                existingItem.setLongitude(lostItemDetails.getLongitude());
            }

            // 先保存更新后的物品
            LostItem updatedItem = lostItemRepository.save(existingItem);

            // === 新增逻辑：在更新后触发重新匹配 ===
            // 仅当物品仍处于“未找到”状态时才触发匹配，避免已找到的物品重复匹配
            if (!updatedItem.getIsFound()) {
                System.out.println("Re-triggering match for updated lost item: " + updatedItem.getId());
                matchingService.matchNewLostItem(updatedItem);
            }
            // === 逻辑结束 ===

            return updatedItem; // 返回更新后的对象
        });
    }

    public boolean deleteLostItem(Long id) {
        checkOwnership(id);
        if (lostItemRepository.existsById(id)) {
            lostItemRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Optional<LostItem> markLostItemAsFound(Long id) {
        checkOwnership(id);
        return lostItemRepository.findById(id).map(item -> {
            item.setIsFound(true);
            return lostItemRepository.save(item);
        });
    }


    public List<LostItem> getLostItemsByUserId(Long userId) {
        return lostItemRepository.findByUserId(userId);
    }
}