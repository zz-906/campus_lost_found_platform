package com.campuslostfoundplatform.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lost_items")
@Data
public class LostItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String itemName;

    private String description;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private LocalDateTime lostTime;

    @Column(nullable = false)
    private String lostLocation;

    private String imageUrl;

    private Boolean isFound = false;

    private Double latitude;
    private Double longitude;


    // === 新增代码开始 ===
    // 定义与Match实体的一对多关系
    // cascade = CascadeType.ALL: 对LostItem的所有操作（包括删除）都会传递到关联的Match记录上
    // orphanRemoval = true: 确保从matches列表中移除的Match记录也会被从数据库中删除
    // === 新增代码结束 ===
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "lostItem", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("lostItem-match") // ✅ 使用与Match类中对应的名称
    private List<Match> matches = new ArrayList<>();
}