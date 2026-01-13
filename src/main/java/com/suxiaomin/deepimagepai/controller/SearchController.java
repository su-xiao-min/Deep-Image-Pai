package com.suxiaomin.deepimagepai.controller;

import com.suxiaomin.deepimagepai.dto.request.SearchRequest;
import com.suxiaomin.deepimagepai.dto.response.ApiResponse;
import com.suxiaomin.deepimagepai.dto.response.SearchResultResponse;
import com.suxiaomin.deepimagepai.service.SearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 检索控制器
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private static final Logger log = LoggerFactory.getLogger(SearchController.class);
    private final SearchService searchService;

    /**
     * 字段检索
     * GET /api/search?author=佚名&dynasty=宋&themes=山水,田园&page=1&size=10
     */
    @GetMapping
    public ApiResponse<SearchResultResponse> fieldSearch(
            @RequestParam(value = "author", required = false) String author,
            @RequestParam(value = "dynasty", required = false) String dynasty,
            @RequestParam(value = "themes", required = false) List<String> themes,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        log.info("字段检索请求：author={}, dynasty={}, themes={}, page={}, size={}",
                author, dynasty, themes, page, size);

        SearchResultResponse response = searchService.fieldSearch(author, dynasty, themes, page, size);
        return ApiResponse.success(response);
    }

    /**
     * 自然语言检索
     * POST /api/search/nl
     */
    @PostMapping("/nl")
    public ApiResponse<SearchResultResponse> naturalLanguageSearch(
            @Valid @RequestBody SearchRequest request
    ) {
        log.info("自然语言检索请求：query={}, page={}, size={}",
                request.getQuery(), request.getPage(), request.getSize());

        SearchResultResponse response = searchService.naturalLanguageSearch(request);
        return ApiResponse.success(response);
    }
}
