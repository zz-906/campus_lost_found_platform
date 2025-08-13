package com.campuslostfoundplatform.repository;

import com.campuslostfoundplatform.entity.LostItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LostItemRepository extends JpaRepository<LostItem, Long> {
    List<LostItem> findByUserId(Long userId);
    List<LostItem> findByIsFoundFalse();
    @Query("SELECT l FROM LostItem l WHERE " +
            "(LOWER(l.itemName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(l.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
            "(:category IS NULL OR l.category = :category) AND " +
            "(:startTime IS NULL OR l.lostTime >= :startTime) AND " +
            "(:endTime IS NULL OR l.lostTime <= :endTime) AND " +
            "l.isFound = false")
    List<LostItem> searchLostItems(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    // ================== 新增的优化方法 ==================

    /**
     * 【优化】使用 JOIN FETCH 一次性查询所有未找到的物品及其关联的用户信息
     */
    @Query("SELECT l FROM LostItem l JOIN FETCH l.user WHERE l.isFound = false")
    List<LostItem> findByIsFoundFalseWithUser();

    /**
     * 【优化】搜索方法，并使用 JOIN FETCH 一次性加载用户信息
     */
    @Query("SELECT l FROM LostItem l JOIN FETCH l.user WHERE " +
            "(LOWER(l.itemName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(l.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
            "(:category IS NULL OR l.category = :category) AND " +
            "(:startTime IS NULL OR l.lostTime >= :startTime) AND " +
            "(:endTime IS NULL OR l.lostTime <= :endTime) AND " +
            "l.isFound = false")
    List<LostItem> searchLostItemsWithUser(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}