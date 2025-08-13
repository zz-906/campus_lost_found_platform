package com.campuslostfoundplatform.controller;

import com.campuslostfoundplatform.dto.SearchRequestDto;
import com.campuslostfoundplatform.dto.SearchResultDto;
import com.campuslostfoundplatform.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    @Autowired
    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping
    public ResponseEntity<List<SearchResultDto>> searchItems(@RequestBody SearchRequestDto requestDto) {
        List<SearchResultDto> results = searchService.searchItems(requestDto);
        return ResponseEntity.ok(results);
    }
}