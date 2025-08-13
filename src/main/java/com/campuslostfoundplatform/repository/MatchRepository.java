package com.campuslostfoundplatform.repository;

import com.campuslostfoundplatform.entity.Match;
import com.campuslostfoundplatform.entity.LostItem;
import com.campuslostfoundplatform.entity.FoundItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {

    List<Match> findByLostItem(LostItem lostItem);

    List<Match> findByFoundItem(FoundItem foundItem);

    List<Match> findByIsNotifiedFalse();

    Optional<Match> findByLostItemAndFoundItem(LostItem lostItem, FoundItem foundItem);

    // ======================================================
    // == 这里是新添加的方法声明 (These are the newly added method declarations) ==
    // ======================================================
    List<Match> findByLostItem_Id(Long lostItemId);

    List<Match> findByFoundItem_Id(Long foundItemId);
    // ======================================================
}