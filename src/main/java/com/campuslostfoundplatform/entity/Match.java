package com.campuslostfoundplatform.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
@Data
public class Match {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lost_item_id", nullable = false)
    @JsonBackReference("lostItem-match") // ✅ 指定唯一名称
    private LostItem lostItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "found_item_id", nullable = false)
    @JsonBackReference("foundItem-match") // ✅ 指定另一个唯一名称
    private FoundItem foundItem;

    @Column(nullable = false)
    private Double matchScore;

    private String matchReason;

    @Column(nullable = false)
    private LocalDateTime matchTime;

    private Boolean isNotified = false;
}
