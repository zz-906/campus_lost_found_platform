package com.campuslostfoundplatform.service;

import com.campuslostfoundplatform.dto.SearchRequestDto;
import com.campuslostfoundplatform.dto.SearchResultDto;
import com.campuslostfoundplatform.entity.FoundItem;
import com.campuslostfoundplatform.entity.LostItem;
import com.campuslostfoundplatform.repository.FoundItemRepository;
import com.campuslostfoundplatform.repository.LostItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SearchService {

    private final LostItemRepository lostItemRepository;
    private final FoundItemRepository foundItemRepository;

    @Autowired
    public SearchService(LostItemRepository lostItemRepository, FoundItemRepository foundItemRepository) {
        this.lostItemRepository = lostItemRepository;
        this.foundItemRepository = foundItemRepository;
    }

    public List<SearchResultDto> searchItems(SearchRequestDto requestDto) {
        String keyword = requestDto.getKeyword() != null ? requestDto.getKeyword() : "";
        String category = requestDto.getCategory();
        LocalDateTime startTime = requestDto.getStartDate() != null ? requestDto.getStartDate().atStartOfDay() : null;
        LocalDateTime endTime = requestDto.getEndDate() != null ? requestDto.getEndDate().atTime(23, 59, 59) : null;

        List<SearchResultDto> results = new ArrayList<>();

        List<LostItem> lostItems = lostItemRepository.searchLostItems(keyword, category, startTime, endTime);
        results.addAll(lostItems.stream().map(this::convertToLostItemSearchResultDto).collect(Collectors.toList()));

        List<FoundItem> foundItems = foundItemRepository.searchFoundItems(keyword, category, startTime, endTime);
        results.addAll(foundItems.stream().map(this::convertToFoundItemSearchResultDto).collect(Collectors.toList()));

        results.sort((r1, r2) -> r2.getEventTime().compareTo(r1.getEventTime()));

        return results;
    }

    private SearchResultDto convertToLostItemSearchResultDto(LostItem item) {
        return new SearchResultDto(item.getId(), "lost", item.getItemName(), item.getDescription(), item.getCategory(),
                item.getLostTime(), item.getLostLocation(), item.getImageUrl(), item.getUser().getId(), item.getIsFound());
    }

    private SearchResultDto convertToFoundItemSearchResultDto(FoundItem item) {
        return new SearchResultDto(item.getId(), "found", item.getItemName(), item.getDescription(), item.getCategory(),
                item.getFoundTime(), item.getFoundLocation(), item.getImageUrl(), item.getUser().getId(), item.getIsReturned());
    }
}