package com.campuslostfoundplatform.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "found_items")
@Data
public class FoundItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String itemName;

    private String description;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private LocalDateTime foundTime;

    @Column(nullable = false)
    private String foundLocation;

    private String imageUrl;

    private Boolean isReturned = false;

    private Double latitude;
    private Double longitude;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // === 新增代码开始 ===
    // 定义与Match实体的一对多关系
    @OneToMany(mappedBy = "foundItem", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("foundItem-match") // ✅ 使用与Match类中对应的名称
    private List<Match> matches = new ArrayList<>();
    // === 新增代码结束 ===
}