package com.campuslostfoundplatform.repository;

import com.campuslostfoundplatform.entity.FoundItem;
import com.campuslostfoundplatform.entity.LostItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FoundItemRepository extends JpaRepository<FoundItem, Long> {
    List<FoundItem> findByUserId(Long userId);
    List<FoundItem> findByIsReturnedFalse();
    @Query("SELECT f FROM FoundItem f WHERE " +
            "(LOWER(f.itemName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(f.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
            "(:category IS NULL OR f.category = :category) AND " +
            "(:startTime IS NULL OR f.foundTime >= :startTime) AND " +
            "(:endTime IS NULL OR f.foundTime <= :endTime) AND " +
            "f.isReturned = false")
    List<FoundItem> searchFoundItems(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    // ================== 新增的优化方法 ==================

    /**
     * 【优化】使用 JOIN FETCH 一次性查询所有未归还的物品及其关联的用户信息
     */
    @Query("SELECT f FROM FoundItem f JOIN FETCH f.user WHERE f.isReturned = false")
    List<FoundItem> findByIsReturnedFalseWithUser();

    /**
     * 【优化】搜索方法，并使用 JOIN FETCH 一次性加载用户信息
     */
    @Query("SELECT f FROM FoundItem f JOIN FETCH f.user WHERE " +
            "(LOWER(f.itemName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(f.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
            "(:category IS NULL OR f.category = :category) AND " +
            "(:startTime IS NULL OR f.foundTime >= :startTime) AND " +
            "(:endTime IS NULL OR f.foundTime <= :endTime) AND " +
            "f.isReturned = false")
    List<FoundItem> searchFoundItemsWithUser(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

}