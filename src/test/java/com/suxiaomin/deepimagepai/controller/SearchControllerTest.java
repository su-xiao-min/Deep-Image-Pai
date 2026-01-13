package com.suxiaomin.deepimagepai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suxiaomin.deepimagepai.dto.request.SearchRequest;
import com.suxiaomin.deepimagepai.dto.response.ApiResponse;
import com.suxiaomin.deepimagepai.dto.response.SearchResultResponse;
import com.suxiaomin.deepimagepai.service.SearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * SearchController 控制器测试类
 * 
 * 测试目标：
 * 1. 验证检索接口的 HTTP 层面行为
 * 2. 验证请求参数校验
 * 3. 验证响应格式
 * 4. 验证异常处理
 * 
 * 测试策略：
 * - 使用 Standalone MockMvc（不依赖 Spring 上下文）
 * - 使用 Mockito 模拟 Service 层
 * - 单元测试级别的 Controller 测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("检索控制器测试")
class SearchControllerTest {

    private MockMvc mockMvc;
    
    @Mock
    private SearchService searchService;
    
    private ObjectMapper objectMapper;
    private SearchController searchController;
    
    private SearchRequest validSearchRequest;
    
    @BeforeEach
    void setUp() {
        // 创建被测试的 Controller 实例
        searchController = new SearchController(searchService);
        
        // 创建 ObjectMapper
        objectMapper = new ObjectMapper();
        
        // 构建 Standalone MockMvc
        mockMvc = MockMvcBuilders.standaloneSetup(searchController).build();
        
        // 准备测试数据
        validSearchRequest = new SearchRequest();
        validSearchRequest.setQuery("山水风景图");
        validSearchRequest.setPage(1);
        validSearchRequest.setSize(10);
    }
    
    // ==================== 测试方法：fieldSearch ====================
    
    @Test
    @DisplayName("应该成功执行字段检索")
    void should_PerformFieldSearch_Successfully_When_ValidRequest() throws Exception {
        // ========== Given ==========
        SearchResultResponse mockResponse = new SearchResultResponse();
        mockResponse.setTotal(0L);
        mockResponse.setPage(1);
        mockResponse.setSize(10);
        mockResponse.setResults(Collections.emptyList());
        
        when(searchService.fieldSearch(anyString(), anyString(), anyList(), anyInt(), anyInt()))
                .thenReturn(mockResponse);
        
        // ========== When & Then ==========
        mockMvc.perform(get("/api/search")
                        .param("author", "佚名")
                        .param("dynasty", "宋")
                        .param("themes", "山水")
                        .param("page", "1")
                        .param("size", "10"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.results").isEmpty());
        
        verify(searchService, times(1)).fieldSearch(
                eq("佚名"), 
                eq("宋"), 
                anyList(), 
                eq(1), 
                eq(10)
        );
    }
    
    @Test
    @DisplayName("应该成功执行无参数字段检索")
    void should_PerformFieldSearch_Successfully_When_NoParams() throws Exception {
        // ========== Given ==========
        SearchResultResponse mockResponse = new SearchResultResponse();
        mockResponse.setTotal(5L);
        mockResponse.setPage(1);
        mockResponse.setSize(10);
        mockResponse.setResults(Collections.emptyList());
        
        when(searchService.fieldSearch(any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(mockResponse);
        
        // ========== When & Then ==========
        mockMvc.perform(get("/api/search")
                        .param("page", "1")
                        .param("size", "10"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(5));
        
        verify(searchService, times(1)).fieldSearch(
                isNull(), 
                isNull(), 
                isNull(), 
                eq(1), 
                eq(10)
        );
    }
    
    @Test
    @DisplayName("应该使用默认分页参数执行字段检索")
    void should_PerformFieldSearch_WithDefaultPagination_When_NoPageParams() throws Exception {
        // ========== Given ==========
        SearchResultResponse mockResponse = new SearchResultResponse();
        mockResponse.setTotal(0L);
        mockResponse.setPage(1);
        mockResponse.setSize(10);
        mockResponse.setResults(Collections.emptyList());
        
        when(searchService.fieldSearch(any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(mockResponse);
        
        // ========== When & Then ==========
        mockMvc.perform(get("/api/search"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(10));
        
        verify(searchService, times(1)).fieldSearch(
                isNull(), 
                isNull(), 
                isNull(), 
                eq(1), 
                eq(10)
        );
    }
    
    // ==================== 测试方法：naturalLanguageSearch ====================
    
    @Test
    @DisplayName("应该成功执行自然语言检索")
    void should_PerformNaturalLanguageSearch_Successfully_When_ValidRequest() throws Exception {
        // ========== Given ==========
        SearchResultResponse mockResponse = new SearchResultResponse();
        mockResponse.setTotal(0L);
        mockResponse.setPage(1);
        mockResponse.setSize(10);
        mockResponse.setResults(Collections.emptyList());
        
        when(searchService.naturalLanguageSearch(any(SearchRequest.class)))
                .thenReturn(mockResponse);
        
        // ========== When & Then ==========
        mockMvc.perform(post("/api/search/nl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validSearchRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.results").isEmpty());
        
        verify(searchService, times(1)).naturalLanguageSearch(any(SearchRequest.class));
    }
    
    @Test
    @DisplayName("应该返回400当自然语言检索缺少query")
    void should_ReturnBadRequest_When_NlSearchMissingQuery() throws Exception {
        // ========== Given ==========
        SearchRequest invalidRequest = new SearchRequest();
        invalidRequest.setPage(1);
        invalidRequest.setSize(10);
        // 缺少 query 字段
        
        // ========== When & Then ==========
        mockMvc.perform(post("/api/search/nl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        
        verify(searchService, never()).naturalLanguageSearch(any(SearchRequest.class));
    }
    
    @Test
    @DisplayName("应该返回400当自然语言检索query为空字符串")
    void should_ReturnBadRequest_When_NlSearchQueryIsEmpty() throws Exception {
        // ========== Given ==========
        SearchRequest invalidRequest = new SearchRequest();
        invalidRequest.setQuery("");
        invalidRequest.setPage(1);
        invalidRequest.setSize(10);
        
        // ========== When & Then ==========
        mockMvc.perform(post("/api/search/nl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        
        verify(searchService, never()).naturalLanguageSearch(any(SearchRequest.class));
    }
    
    // ==================== 测试方法：异常处理 ====================
    
    @Test
    @DisplayName("应该返回500当字段检索Service抛出异常")
    void should_Return500_When_FieldSearchServiceThrowsException() throws Exception {
        // ========== Given ==========
        when(searchService.fieldSearch(isNull(), isNull(), isNull(), eq(1), eq(10)))
                .thenThrow(new RuntimeException("Elasticsearch connection failed"));
        
        // ========== When & Then ==========
        try {
            mockMvc.perform(get("/api/search")
                            .param("page", "1")
                            .param("size", "10"))
                    .andDo(print());
            assertTrue(false, "应该抛出异常");
        } catch (Exception e) {
            assertTrue(e.getCause() instanceof RuntimeException);
            assertEquals("Elasticsearch connection failed", e.getCause().getMessage());
            
            verify(searchService, times(1)).fieldSearch(
                    isNull(), 
                    isNull(), 
                    isNull(), 
                    eq(1), 
                    eq(10)
            );
        }
    }
    
    @Test
    @DisplayName("应该返回500当自然语言检索Service抛出异常")
    void should_Return500_When_NlSearchServiceThrowsException() throws Exception {
        // ========== Given ==========
        when(searchService.naturalLanguageSearch(any(SearchRequest.class)))
                .thenThrow(new RuntimeException("Embedding service unavailable"));
        
        // ========== When & Then ==========
        try {
            mockMvc.perform(post("/api/search/nl")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validSearchRequest)))
                    .andDo(print());
            assertTrue(false, "应该抛出异常");
        } catch (Exception e) {
            assertTrue(e.getCause() instanceof RuntimeException);
            assertEquals("Embedding service unavailable", e.getCause().getMessage());
            
            verify(searchService, times(1)).naturalLanguageSearch(any(SearchRequest.class));
        }
    }
    
    // ==================== 测试方法：边界条件 ====================
    
    @Test
    @DisplayName("应该成功处理超长query的自然语言检索")
    void should_HandleNlSearch_Successfully_When_QueryIsVeryLong() throws Exception {
        // ========== Given ==========
        SearchRequest longQueryRequest = new SearchRequest();
        longQueryRequest.setQuery("a".repeat(1000));
        longQueryRequest.setPage(1);
        longQueryRequest.setSize(10);
        
        SearchResultResponse mockResponse = new SearchResultResponse();
        mockResponse.setTotal(0L);
        mockResponse.setPage(1);
        mockResponse.setSize(10);
        mockResponse.setResults(Collections.emptyList());
        
        when(searchService.naturalLanguageSearch(any(SearchRequest.class)))
                .thenReturn(mockResponse);
        
        // ========== When & Then ==========
        mockMvc.perform(post("/api/search/nl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(longQueryRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
        
        verify(searchService, times(1)).naturalLanguageSearch(any(SearchRequest.class));
    }
    
    @Test
    @DisplayName("应该返回415当Content-Type不是JSON时")
    void should_Return415_When_ContentTypeIsNotJson() throws Exception {
        // ========== When & Then ==========
        mockMvc.perform(post("/api/search/nl")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("{\"query\":\"山水图\"}"))
                .andDo(print())
                .andExpect(status().isUnsupportedMediaType());
        
        verify(searchService, never()).naturalLanguageSearch(any(SearchRequest.class));
    }
    
    @Test
    @DisplayName("应该返回404当URL路径错误时")
    void should_ReturnNotFound_When_UrlPathIsWrong() throws Exception {
        // ========== When & Then ==========
        mockMvc.perform(get("/api/wrong-search-path"))
                .andDo(print())
                .andExpect(status().isNotFound());
        
        verify(searchService, never()).fieldSearch(any(), any(), any(), anyInt(), anyInt());
        verify(searchService, never()).naturalLanguageSearch(any(SearchRequest.class));
    }
}