package com.campuslostfoundplatform.controller;

import com.campuslostfoundplatform.dto.FoundItemResponseDto; // 导入响应DTO
import com.campuslostfoundplatform.entity.FoundItem;
import com.campuslostfoundplatform.service.FoundItemService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/found-items")
public class FoundItemController {

    private final FoundItemService foundItemService;
    private final ObjectMapper objectMapper;

    @Autowired
    public FoundItemController(FoundItemService foundItemService, ObjectMapper objectMapper) {
        this.foundItemService = foundItemService;
        this.objectMapper = objectMapper;
    }

    @PostMapping
    public ResponseEntity<?> createFoundItem(
            @RequestPart("item") String foundItemJson,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        try {
            FoundItem foundItem = objectMapper.readValue(foundItemJson, FoundItem.class);
            FoundItem createdItem = foundItemService.createFoundItem(foundItem, file);
            // 返回 DTO 而不是 Entity
            return new ResponseEntity<>(FoundItemResponseDto.fromEntity(createdItem), HttpStatus.CREATED);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("无效的物品信息格式: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<FoundItemResponseDto>> getAllFoundItems() {
        List<FoundItem> foundItems = foundItemService.getAllFoundItems();
        // 将 List<Entity> 转换为 List<DTO>
        List<FoundItemResponseDto> responseDtos = foundItems.stream()
                .map(FoundItemResponseDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FoundItemResponseDto> getFoundItemById(@PathVariable Long id) {
        return foundItemService.getFoundItemById(id)
                .map(FoundItemResponseDto::fromEntity) // 将 Entity 转换为 DTO
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<FoundItemResponseDto> updateFoundItem(@PathVariable Long id, @RequestBody FoundItem foundItemDetails) {
        return foundItemService.updateFoundItem(id, foundItemDetails)
                .map(FoundItemResponseDto::fromEntity) // 将 Entity 转换为 DTO
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFoundItem(@PathVariable Long id) {
        boolean isDeleted = foundItemService.deleteFoundItem(id);
        return isDeleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/returned")
    public ResponseEntity<FoundItemResponseDto> markAsReturned(@PathVariable Long id) {
        return foundItemService.markFoundItemAsReturned(id)
                .map(FoundItemResponseDto::fromEntity) // 将 Entity 转换为 DTO
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FoundItemResponseDto>> getFoundItemsByUser(@PathVariable Long userId) {
        List<FoundItem> items = foundItemService.getFoundItemsByUserId(userId);
        // 将 List<Entity> 转换为 List<DTO>
        List<FoundItemResponseDto> responseDtos = items.stream()
                .map(FoundItemResponseDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDtos);
    }
}