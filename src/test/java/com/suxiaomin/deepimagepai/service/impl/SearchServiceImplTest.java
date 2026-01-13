package com.suxiaomin.deepimagepai.service.impl;

import com.suxiaomin.deepimagepai.dto.EsSearchResult;
import com.suxiaomin.deepimagepai.dto.request.SearchRequest;
import com.suxiaomin.deepimagepai.dto.response.SearchResultResponse;
import com.suxiaomin.deepimagepai.entity.Image;
import com.suxiaomin.deepimagepai.enums.ResourceStatus;
import com.suxiaomin.deepimagepai.mapper.ImageMapper;
import com.suxiaomin.deepimagepai.service.EmbeddingService;
import com.suxiaomin.deepimagepai.service.ElasticsearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * SearchServiceImpl 单元测试类
 *
 * 测试目标：
 * 1. 验证字段检索逻辑的正确性
 * 2. 验证自然语言检索逻辑的正确性
 * 3. 验证与依赖服务的交互
 * 4. 验证异常处理
 * 5. 验证状态过滤（只返回 AVAILABLE 状态的图片）
 * 6. 验证分页逻辑
 *
 * 测试策略：
 * - 使用 Mockito 框架进行依赖模拟
 * - 使用 @Mock 注解创建模拟对象
 * - 使用 @InjectMocks 注解自动注入依赖
 * - 测试方法命名规范：should_期望行为_when_测试条件
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("检索服务测试")
class SearchServiceImplTest {

    // ==================== Mock 对象声明 ====================

    @Mock
    private ElasticsearchService elasticsearchService; // 模拟 Elasticsearch 服务

    @Mock
    private EmbeddingService embeddingService; // 模拟 Embedding 服务

    @Mock
    private ImageMapper imageMapper; // 模拟 MyBatis Mapper

    // ==================== 被测试对象 ====================

    @InjectMocks
    private SearchServiceImpl searchService; // 被测试的服务类

    // ==================== 测试数据准备 ====================

    private Image testImage1;
    private Image testImage2;
    private Map<String, Object> esDoc1;
    private Map<String, Object> esDoc2;

    /**
     * 初始化测试数据
     */
    @BeforeEach
    void setUp() {
        // 初始化测试图片实体 1
        testImage1 = new Image();
        testImage1.setImageId("img_001");
        testImage1.setTitle("秋山图");
        testImage1.setDynasty("宋");
        testImage1.setAuthor("佚名");
        testImage1.setThemes(List.of("山水", "田园"));
        testImage1.setImageUrl("https://oss.example.com/image1.jpg");
        testImage1.setRawOcrDetail("画面描绘群山缭绕，秋叶纷飞");
        testImage1.setResourceStatus(ResourceStatus.AVAILABLE);

        // 初始化测试图片实体 2
        testImage2 = new Image();
        testImage2.setImageId("img_002");
        testImage2.setTitle("春江图");
        testImage2.setDynasty("唐");
        testImage2.setAuthor("李白");
        testImage2.setThemes(List.of("人物", "山水"));
        testImage2.setImageUrl("https://oss.example.com/image2.jpg");
        testImage2.setRawOcrDetail("江水清澈，人物栩栩如生");
        testImage2.setResourceStatus(ResourceStatus.AVAILABLE);

        // 初始化 ES 文档 1
        esDoc1 = new HashMap<>();
        esDoc1.put("image_id", "img_001");
        esDoc1.put("title", "秋山图");
        esDoc1.put("author", "佚名");
        esDoc1.put("dynasty", "宋");
        esDoc1.put("themes", List.of("山水", "田园"));
        esDoc1.put("detail", "画面描绘群山缭绕，秋叶纷飞");
        esDoc1.put("_score", 0.95);

        // 初始化 ES 文档 2
        esDoc2 = new HashMap<>();
        esDoc2.put("image_id", "img_002");
        esDoc2.put("title", "春江图");
        esDoc2.put("author", "李白");
        esDoc2.put("dynasty", "唐");
        esDoc2.put("themes", List.of("人物", "山水"));
        esDoc2.put("detail", "江水清澈，人物栩栩如生");
        esDoc2.put("_score", 0.88);
    }

    // ==================== 测试方法：fieldSearch ====================

    /**
     * 测试场景：成功按作者进行字段检索
     *
     * 测试步骤：
     * 1. 模拟 elasticsearchService.searchWithPagination() 返回 ES 文档
     * 2. 模拟 imageMapper.selectById() 返回图片实体
     * 3. 调用 fieldSearch() 方法
     * 4. 验证返回结果
     */
    @Test
    @DisplayName("应该成功按作者进行字段检索")
    void should_FieldSearchByAuthor_Successfully_When_ValidRequest() throws IOException {
        // ========== Given（准备测试数据） ==========

        String author = "佚名";
        int page = 1;
        int size = 10;

        // 模拟 ES 返回结果
        List<Map<String, Object>> esResults = List.of(esDoc1);
        when(elasticsearchService.searchWithPagination(any(), eq(0), eq(size)))
                .thenReturn(new EsSearchResult((long) esResults.size(), esResults));

        // 模拟数据库返回图片实体
        when(imageMapper.selectById("img_001")).thenReturn(testImage1);

        // ========== When（执行被测试方法） ==========

        SearchResultResponse response = searchService.fieldSearch(author, null, null, page, size);

        // ========== Then（验证结果） ==========

        // 1. 验证返回值不为空
        assertNotNull(response, "返回值不应为空");

        // 2. 验证结果数量
        assertEquals(1, response.getResults().size(), "应该返回 1 条结果");

        // 3. 验证结果内容
        SearchResultResponse.ImageSearchItem item = response.getResults().get(0);
        assertEquals("img_001", item.getImageId(), "imageId 应该匹配");
        assertEquals("秋山图", item.getTitle(), "标题应该匹配");
        assertEquals("佚名", item.getAuthor(), "作者应该匹配");
        assertEquals("宋", item.getDynasty(), "朝代应该匹配");
        assertEquals(0.95f, item.getScore(), "相关度分数应该匹配");

        // 4. 验证方法调用
        verify(elasticsearchService, times(1)).searchWithPagination(any(), eq(0), eq(size));
        verify(imageMapper, times(1)).selectById("img_001");
    }

    /**
     * 测试场景：成功按朝代和主题进行字段检索
     */
    @Test
    @DisplayName("应该成功按朝代和主题进行字段检索")
    void should_FieldSearchByDynastyAndThemes_Successfully_When_ValidRequest() throws IOException {
        // ========== Given ==========

        String dynasty = "宋";
        List<String> themes = List.of("山水");
        int page = 1;
        int size = 10;

        List<Map<String, Object>> esResults = List.of(esDoc1);
        when(elasticsearchService.searchWithPagination(any(), eq(0), eq(size)))
                .thenReturn(new EsSearchResult((long) esResults.size(), esResults));
        when(imageMapper.selectById("img_001")).thenReturn(testImage1);

        // ========== When ==========

        SearchResultResponse response = searchService.fieldSearch(null, dynasty, themes, page, size);

        // ========== Then ==========

        assertNotNull(response, "返回值不应为空");
        assertEquals(1, response.getResults().size(), "应该返回 1 条结果");
        assertEquals("img_001", response.getResults().get(0).getImageId(), "imageId 应该匹配");

        verify(elasticsearchService, times(1)).searchWithPagination(any(), eq(0), eq(size));
        verify(imageMapper, times(1)).selectById("img_001");
    }

    /**
     * 测试场景：无条件查询应该抛出异常
     *
     * 验证：至少需要一个查询条件（author、dynasty 或 themes）
     */
    @Test
    @DisplayName("应该抛出异常当无条件查询时")
    void should_ThrowException_When_FieldSearchWithNoConditions() throws IOException {
        // ========== Given ==========

        int page = 1;
        int size = 10;

        // ========== When & Then ==========

        // 验证抛出 IllegalArgumentException 异常
        assertThrows(IllegalArgumentException.class,
                () -> searchService.fieldSearch(null, null, null, page, size),
                "应该抛出 IllegalArgumentException 异常");

        // 验证 ES 服务没有被调用
        verify(elasticsearchService, never()).searchWithPagination(any(), anyInt(), anyInt());
    }

    /**
     * 测试场景：字段检索应该过滤掉非 AVAILABLE 状态的图片
     *
     * 验证：只返回 AVAILABLE 状态的图片
     */
    @Test
    @DisplayName("应该过滤掉非AVAILABLE状态的图片")
    void should_FilterNonAvailableImages_When_FieldSearch() throws IOException {
        // ========== Given ==========

        String author = "佚名";

        // 创建一个非 AVAILABLE 状态的图片
        Image failedImage = new Image();
        failedImage.setImageId("img_003");
        failedImage.setResourceStatus(ResourceStatus.FAILED);

        Map<String, Object> esDoc3 = new HashMap<>();
        esDoc3.put("image_id", "img_003");
        esDoc3.put("_score", 0.75);

        // ES 返回两条记录
        List<Map<String, Object>> esResults = List.of(esDoc1, esDoc3);
        when(elasticsearchService.searchWithPagination(any(), eq(0), eq(10)))
                .thenReturn(new EsSearchResult((long) esResults.size(), esResults));

        // 数据库返回对应的图片实体（一个是 AVAILABLE，一个是 FAILED）
        when(imageMapper.selectById("img_001")).thenReturn(testImage1); // AVAILABLE
        when(imageMapper.selectById("img_003")).thenReturn(failedImage); // FAILED

        // ========== When ==========

        SearchResultResponse response = searchService.fieldSearch(author, null, null, 1, 10);

        // ========== Then ==========

        // 应该只返回 1 条结果（过滤掉了 INDEX_FAILED 状态的图片）
        assertEquals(1, response.getResults().size(), "应该只返回 AVAILABLE 状态的图片");
        assertEquals("img_001", response.getResults().get(0).getImageId(), "应该返回 AVAILABLE 状态的图片");

        verify(imageMapper, times(1)).selectById("img_001");
        verify(imageMapper, times(1)).selectById("img_003");
    }

    /**
     * 测试场景：字段检索返回空结果
     */
    @Test
    @DisplayName("应该返回空结果当没有匹配的图片")
    void should_ReturnEmptyResults_When_FieldSearchNoMatches() throws IOException {
        // ========== Given ==========

        String author = "不存在的作者";
        int page = 1;
        int size = 10;

        // 模拟 ES 返回空结果
        when(elasticsearchService.searchWithPagination(any(), eq(0), eq(size)))
                .thenReturn(new EsSearchResult(0L, new ArrayList<>()));

        // ========== When ==========

        SearchResultResponse response = searchService.fieldSearch(author, null, null, page, size);

        // ========== Then ==========

        assertNotNull(response, "返回值不应为空");
        assertTrue(response.getResults().isEmpty(), "应该返回空结果列表");
        assertEquals(0L, response.getTotal(), "总数应该为 0");

        // 验证数据库查询没有被调用
        verify(imageMapper, never()).selectById(anyString());
    }

    /**
     * 测试场景：字段检索第二页数据
     *
     * 验证分页参数计算正确
     */
    @Test
    @DisplayName("应该正确计算分页参数")
    void should_CalculatePaginationCorrectly_When_FieldSearchSecondPage() throws IOException {
        // ========== Given ==========

        String author = "佚名";
        int page = 2;
        int size = 10;
        int expectedOffset = (page - 1) * size; // 10

        when(elasticsearchService.searchWithPagination(any(), eq(expectedOffset), eq(size)))
                .thenReturn(new EsSearchResult(0L, new ArrayList<>()));

        // ========== When ==========

        searchService.fieldSearch(author, null, null, page, size);

        // ========== Then ==========

        // 验证 offset 计算正确：(2 - 1) * 10 = 10
        verify(elasticsearchService, times(1)).searchWithPagination(any(), eq(10), eq(size));
    }

    /**
     * 测试场景：字段检索时发生 IO 异常
     *
     * 验证：异常应该被捕获，返回空结果而不是抛出异常
     */
    @Test
    @DisplayName("应该处理IO异常并返回空结果")
    void should_HandleIOException_When_FieldSearchFails() throws IOException {
        // ========== Given ==========

        String author = "佚名";
        int page = 1;
        int size = 10;

        // 模拟 ES 抛出 IO 异常
        when(elasticsearchService.searchWithPagination(any(), anyInt(), anyInt()))
                .thenThrow(new IOException("ES 连接失败"));

        // ========== When ==========

        SearchResultResponse response = searchService.fieldSearch(author, null, null, page, size);

        // ========== Then ==========

        // 验证返回空结果而不是抛出异常
        assertNotNull(response, "返回值不应为空");
        assertTrue(response.getResults().isEmpty(), "应该返回空结果列表");
        assertEquals(0L, response.getTotal(), "总数应该为 0");
    }

    // ==================== 测试方法：naturalLanguageSearch ====================

    /**
     * 测试场景：成功进行自然语言检索
     *
     * 测试步骤：
     * 1. 模拟 embeddingService.generateEmbedding() 返回查询向量
     * 2. 模拟 elasticsearchService.vectorSearch() 返回 ES 文档
     * 3. 模拟 imageMapper.selectById() 返回图片实体
     * 4. 调用 naturalLanguageSearch() 方法
     * 5. 验证返回结果
     */
    @Test
    @DisplayName("应该成功进行自然语言检索")
    void should_NaturalLanguageSearch_Successfully_When_ValidRequest() throws Exception {
        // ========== Given ==========

        SearchRequest request = new SearchRequest();
        request.setQuery("描绘秋天山林的宋代山水画");
        request.setPage(1);
        request.setSize(10);

        // 模拟生成查询向量（1024 维）
        float[] queryEmbedding = new float[1024];
        when(embeddingService.generateEmbedding(request.getQuery())).thenReturn(queryEmbedding);

        // 模拟 ES 向量检索返回结果
        List<Map<String, Object>> esResults = List.of(esDoc1, esDoc2);
        when(elasticsearchService.vectorSearch(eq(queryEmbedding), eq(10)))
                .thenReturn(new EsSearchResult((long) esResults.size(), esResults));

        // 模拟数据库返回图片实体
        when(imageMapper.selectById("img_001")).thenReturn(testImage1);
        when(imageMapper.selectById("img_002")).thenReturn(testImage2);

        // ========== When ==========

        SearchResultResponse response = searchService.naturalLanguageSearch(request);

        // ========== Then ==========

        // 1. 验证返回值不为空
        assertNotNull(response, "返回值不应为空");

        // 2. 验证返回 2 条结果
        assertEquals(2, response.getResults().size(), "应该返回 2 条结果");

        // 3. 验证结果内容
        assertEquals("img_001", response.getResults().get(0).getImageId(), "第一个结果 imageId 应该匹配");
        assertEquals("img_002", response.getResults().get(1).getImageId(), "第二个结果 imageId 应该匹配");
        assertEquals(0.95f, response.getResults().get(0).getScore(), "第一个结果分数应该匹配");

        // 4. 验证方法调用
        verify(embeddingService, times(1)).generateEmbedding(request.getQuery());
        verify(elasticsearchService, times(1)).vectorSearch(eq(queryEmbedding), eq(10));
        verify(imageMapper, times(1)).selectById("img_001");
        verify(imageMapper, times(1)).selectById("img_002");
    }

    /**
     * 测试场景：自然语言检索超过最大结果限制
     *
     * 验证：向量检索最多返回 100 条结果，不支持深度分页
     */
    @Test
    @DisplayName("应该限制最大结果数量")
    void should_LimitMaxResults_When_NaturalLanguageSearchExceedsLimit() throws Exception {
        // ========== Given ==========

        SearchRequest request = new SearchRequest();
        request.setQuery("山水画");
        request.setPage(11); // 第 11 页，超出限制
        request.setSize(10); // (11 - 1) * 10 = 100，刚好达到限制

        // 模拟生成查询向量
        float[] queryEmbedding = new float[1024];
        when(embeddingService.generateEmbedding(request.getQuery())).thenReturn(queryEmbedding);

        // ========== When ==========

        SearchResultResponse response = searchService.naturalLanguageSearch(request);

        // ========== Then ==========

        // 验证返回空结果（因为超出分页限制）
        assertNotNull(response, "返回值不应为空");
        assertTrue(response.getResults().isEmpty(), "应该返回空结果列表");
        assertEquals(11, response.getPage(), "页码应该保持原值");
        assertEquals(10, response.getSize(), "每页数量应该保持原值");

        // 验证没有调用 ES 向量检索
        verify(elasticsearchService, never()).vectorSearch(any(), anyInt());
    }

    /**
     * 测试场景：自然语言检索第二页数据
     *
     * 验证分页逻辑正确（从 ES 获取 page * size 条数据，然后内存分页）
     */
    @Test
    @DisplayName("应该正确处理分页逻辑")
    void should_HandlePaginationCorrectly_When_NaturalLanguageSearchSecondPage() throws Exception {
        // ========== Given ==========

        SearchRequest request = new SearchRequest();
        request.setQuery("山水画");
        request.setPage(2);
        request.setSize(10);

        float[] queryEmbedding = new float[1024];
        when(embeddingService.generateEmbedding(request.getQuery())).thenReturn(queryEmbedding);

        // 模拟 ES 返回 15 条结果
        List<Map<String, Object>> esResults = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            Map<String, Object> doc = new HashMap<>();
            doc.put("image_id", "img_" + String.format("%03d", i));
            doc.put("_score", 1.0 - i * 0.01);
            esResults.add(doc);
        }

        when(elasticsearchService.vectorSearch(eq(queryEmbedding), eq(20))) // page * size = 20
                .thenReturn(new EsSearchResult((long) esResults.size(), esResults));

        // 模拟数据库返回 15 个图片实体
        for (int i = 1; i <= 15; i++) {
            Image image = new Image();
            image.setImageId("img_" + String.format("%03d", i));
            image.setTitle("图片" + i);
            image.setResourceStatus(ResourceStatus.AVAILABLE);
            when(imageMapper.selectById("img_" + String.format("%03d", i))).thenReturn(image);
        }

        // ========== When ==========

        SearchResultResponse response = searchService.naturalLanguageSearch(request);

        // ========== Then ==========

        // 验证返回第二页的 10 条结果（从第 11 条到第 15 条，因为只有 15 条）
        assertEquals(5, response.getResults().size(), "应该返回 5 条结果（第 11-15 条）");
        assertEquals(15L, response.getTotal(), "总数应该是 15");
        assertEquals(2, response.getPage(), "页码应该是 2");

        // 验证调用 ES 检索时请求了 20 条（page * size）
        verify(elasticsearchService, times(1)).vectorSearch(eq(queryEmbedding), eq(20));
    }

    /**
     * 测试场景：自然语言检索应该过滤掉非 AVAILABLE 状态的图片
     */
    @Test
    @DisplayName("应该过滤掉非AVAILABLE状态的图片")
    void should_FilterNonAvailableImages_When_NaturalLanguageSearch() throws Exception {
        // ========== Given ==========

        SearchRequest request = new SearchRequest();
        request.setQuery("山水画");
        request.setPage(1);
        request.setSize(10);

        float[] queryEmbedding = new float[1024];
        when(embeddingService.generateEmbedding(request.getQuery())).thenReturn(queryEmbedding);

        // ES 返回 2 条记录
        List<Map<String, Object>> esResults = List.of(esDoc1, esDoc2);
        when(elasticsearchService.vectorSearch(eq(queryEmbedding), eq(10)))
                .thenReturn(new EsSearchResult((long) esResults.size(), esResults));

        // 数据库返回：一个是 AVAILABLE，一个是 FAILED
        when(imageMapper.selectById("img_001")).thenReturn(testImage1); // AVAILABLE

        Image failedImage = new Image();
        failedImage.setImageId("img_002");
        failedImage.setResourceStatus(ResourceStatus.FAILED);
        when(imageMapper.selectById("img_002")).thenReturn(failedImage); // FAILED

        // ========== When ==========

        SearchResultResponse response = searchService.naturalLanguageSearch(request);

        // ========== Then ==========

        // 应该只返回 1 条结果（过滤掉了 FAILED 状态的图片）
        assertEquals(1, response.getResults().size(), "应该只返回 AVAILABLE 状态的图片");
        assertEquals("img_001", response.getResults().get(0).getImageId(), "应该返回 AVAILABLE 状态的图片");
    }

    /**
     * 测试场景：自然语言检索返回空结果
     */
    @Test
    @DisplayName("应该返回空结果当没有匹配的图片")
    void should_ReturnEmptyResults_When_NaturalLanguageSearchNoMatches() throws Exception {
        // ========== Given ==========

        SearchRequest request = new SearchRequest();
        request.setQuery("不存在的查询内容");
        request.setPage(1);
        request.setSize(10);

        float[] queryEmbedding = new float[1024];
        when(embeddingService.generateEmbedding(request.getQuery())).thenReturn(queryEmbedding);

        // 模拟 ES 返回空结果
        when(elasticsearchService.vectorSearch(eq(queryEmbedding), eq(10)))
                .thenReturn(new EsSearchResult(0L, new ArrayList<>()));

        // ========== When ==========

        SearchResultResponse response = searchService.naturalLanguageSearch(request);

        // ========== Then ==========

        assertNotNull(response, "返回值不应为空");
        assertTrue(response.getResults().isEmpty(), "应该返回空结果列表");
        assertEquals(0L, response.getTotal(), "总数应该为 0");

        // 验证数据库查询没有被调用
        verify(imageMapper, never()).selectById(anyString());
    }

    /**
     * 测试场景：自然语言检索时发生异常
     *
     * 验证：异常应该被捕获，返回空结果而不是抛出异常
     */
    @Test
    @DisplayName("应该处理异常并返回空结果")
    void should_HandleException_When_NaturalLanguageSearchFails() throws Exception {
        // ========== Given ==========

        SearchRequest request = new SearchRequest();
        request.setQuery("查询内容");
        request.setPage(1);
        request.setSize(10);

        // 模拟 Embedding 服务抛出异常
        when(embeddingService.generateEmbedding(request.getQuery()))
                .thenThrow(new RuntimeException("Embedding 服务异常"));

        // ========== When ==========

        SearchResultResponse response = searchService.naturalLanguageSearch(request);

        // ========== Then ==========

        // 验证返回空结果而不是抛出异常
        assertNotNull(response, "返回值不应为空");
        assertTrue(response.getResults().isEmpty(), "应该返回空结果列表");
        assertEquals(0L, response.getTotal(), "总数应该为 0");
    }

    // ==================== 边界测试 ====================

    /**
     * 测试场景：字段检索包含空字符串的条件
     *
     * 验证：空字符串应该被忽略，不作为查询条件
     */
    @Test
    @DisplayName("应该忽略空字符串条件")
    void should_IgnoreEmptyStringConditions_When_FieldSearch() throws IOException {
        // ========== Given ==========

        String author = "";  // 空字符串
        String dynasty = "宋"; // 有效条件
        List<String> themes = List.of("山水");

        when(elasticsearchService.searchWithPagination(any(), eq(0), eq(10)))
                .thenReturn(new EsSearchResult(1L, List.of(esDoc1)));
        when(imageMapper.selectById("img_001")).thenReturn(testImage1);

        // ========== When ==========

        SearchResultResponse response = searchService.fieldSearch(author, dynasty, themes, 1, 10);

        // ========== Then ==========

        // 验证返回成功（因为还有有效的查询条件）
        assertNotNull(response, "返回值不应为空");
        assertEquals(1, response.getResults().size(), "应该返回 1 条结果");

        verify(elasticsearchService, times(1)).searchWithPagination(any(), eq(0), eq(10));
    }

    /**
     * 测试场景：图片在 MySQL 中不存在
     *
     * 验证：ES 返回的图片 ID 在 MySQL 中不存在时，应该被跳过
     */
    @Test
    @DisplayName("应该跳过MySQL中不存在的图片")
    void should_SkipMissingImages_When_ImageNotInDatabase() throws IOException {
        // ========== Given ==========

        SearchRequest request = new SearchRequest();
        request.setQuery("查询内容");
        request.setPage(1);
        request.setSize(10);

        float[] queryEmbedding = new float[1024];
        when(embeddingService.generateEmbedding(request.getQuery())).thenReturn(queryEmbedding);

        // ES 返回 2 条记录
        List<Map<String, Object>> esResults = List.of(esDoc1, esDoc2);
        when(elasticsearchService.vectorSearch(eq(queryEmbedding), eq(10)))
                .thenReturn(new EsSearchResult((long) esResults.size(), esResults));

        // 数据库只返回 1 条（img_002 不存在）
        when(imageMapper.selectById("img_001")).thenReturn(testImage1);
        when(imageMapper.selectById("img_002")).thenReturn(null); // 不存在

        // ========== When ==========

        SearchResultResponse response = searchService.naturalLanguageSearch(request);

        // ========== Then ==========

        // 应该只返回 1 条结果（跳过了不存在的 img_002）
        assertEquals(1, response.getResults().size(), "应该跳过不存在的图片");
        assertEquals("img_001", response.getResults().get(0).getImageId(), "应该返回存在的图片");
    }

    // ==================== 测试总结 ====================

    /**
     * 测试覆盖范围总结：
     *
     * 1. 字段检索（fieldSearch）：
     *    ✅ 按作者检索
     *    ✅ 按朝代和主题检索
     *    ✅ 无条件查询抛出异常
     *    ✅ 过滤非 AVAILABLE 状态的图片
     *    ✅ 返回空结果
     *    ✅ 分页参数计算
     *    ✅ IO 异常处理
     *    ✅ 空字符串条件处理
     *
     * 2. 自然语言检索（naturalLanguageSearch）：
     *    ✅ 成功检索
     *    ✅ 超过最大结果限制（100 条）
     *    ✅ 分页逻辑
     *    ✅ 过滤非 AVAILABLE 状态的图片
     *    ✅ 返回空结果
     *    ✅ 异常处理
     *    ✅ 跳过 MySQL 中不存在的图片
     *
     * 3. 核心验证点：
     *    ✅ 状态过滤（只返回 AVAILABLE）
     *    ✅ 分页逻辑正确
     *    ✅ 异常不抛出，返回空结果
     *    ✅ 依赖服务正确调用
     */
}
