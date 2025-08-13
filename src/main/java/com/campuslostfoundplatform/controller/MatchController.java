package com.campuslostfoundplatform.controller;

import com.campuslostfoundplatform.dto.MatchDto;
import com.campuslostfoundplatform.entity.Match;
import com.campuslostfoundplatform.service.MatchingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchingService matchingService;

    @Autowired
    public MatchController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @GetMapping("/lost-item/{lostItemId}")
    public ResponseEntity<List<MatchDto>> getMatchesByLostItemId(@PathVariable Long lostItemId) {
        List<Match> matches = matchingService.getMatchRepository().findByLostItem_Id(lostItemId);
        List<MatchDto> dtos = matches.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/found-item/{foundItemId}")
    public ResponseEntity<List<MatchDto>> getMatchesByFoundItemId(@PathVariable Long foundItemId) {
        List<Match> matches = matchingService.getMatchRepository().findByFoundItem_Id(foundItemId);
        List<MatchDto> dtos = matches.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private MatchDto convertToDto(Match match) {
        return new MatchDto(
                match.getId(),
                match.getLostItem().getId(), match.getLostItem().getItemName(), match.getLostItem().getCategory(),
                match.getLostItem().getLostLocation(), match.getLostItem().getUser().getId(),
                match.getFoundItem().getId(), match.getFoundItem().getItemName(), match.getFoundItem().getCategory(),
                match.getFoundItem().getFoundLocation(), match.getFoundItem().getUser().getId(),
                match.getMatchScore(), match.getMatchReason(), match.getMatchTime(), match.getIsNotified()
        );
    }
}