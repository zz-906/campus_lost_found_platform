package com.campuslostfoundplatform.controller;

import com.campuslostfoundplatform.dto.LostItemResponseDto; // 导入响应DTO
import com.campuslostfoundplatform.entity.LostItem;
import com.campuslostfoundplatform.service.LostItemService;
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
@RequestMapping("/api/lost-items")
public class LostItemController {

    private final LostItemService lostItemService;
    private final ObjectMapper objectMapper;

    @Autowired
    public LostItemController(LostItemService lostItemService, ObjectMapper objectMapper) {
        this.lostItemService = lostItemService;
        this.objectMapper = objectMapper;
    }

    @PostMapping
    public ResponseEntity<?> createLostItem(
            @RequestPart("item") String lostItemJson,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        try {
            LostItem lostItem = objectMapper.readValue(lostItemJson, LostItem.class);
            LostItem createdItem = lostItemService.createLostItem(lostItem, file);
            // 返回 DTO 而不是 Entity
            return new ResponseEntity<>(LostItemResponseDto.fromEntity(createdItem), HttpStatus.CREATED);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("无效的物品信息格式: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<LostItemResponseDto>> getAllLostItems() {
        List<LostItem> lostItems = lostItemService.getAllLostItems();
        // 将 List<Entity> 转换为 List<DTO>
        List<LostItemResponseDto> responseDtos = lostItems.stream()
                .map(LostItemResponseDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LostItemResponseDto> getLostItemById(@PathVariable Long id) {
        return lostItemService.getLostItemById(id)
                .map(LostItemResponseDto::fromEntity) // 将 Entity 转换为 DTO
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<LostItemResponseDto> updateLostItem(@PathVariable Long id, @RequestBody LostItem lostItemDetails) {
        return lostItemService.updateLostItem(id, lostItemDetails)
                .map(LostItemResponseDto::fromEntity) // 将 Entity 转换为 DTO
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLostItem(@PathVariable Long id) {
        boolean isDeleted = lostItemService.deleteLostItem(id);
        return isDeleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/found")
    public ResponseEntity<LostItemResponseDto> markAsFound(@PathVariable Long id) {
        return lostItemService.markLostItemAsFound(id)
                .map(LostItemResponseDto::fromEntity) // 将 Entity 转换为 DTO
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LostItemResponseDto>> getLostItemsByUser(@PathVariable Long userId) {
        List<LostItem> items = lostItemService.getLostItemsByUserId(userId);
        // 将 List<Entity> 转换为 List<DTO>
        List<LostItemResponseDto> responseDtos = items.stream()
                .map(LostItemResponseDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDtos);
    }
}