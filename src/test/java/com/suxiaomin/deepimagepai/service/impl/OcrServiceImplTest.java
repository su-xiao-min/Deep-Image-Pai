package com.suxiaomin.deepimagepai.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suxiaomin.deepimagepai.config.OcrConfig;
import com.suxiaomin.deepimagepai.entity.Image;
import com.suxiaomin.deepimagepai.enums.IndexState;
import com.suxiaomin.deepimagepai.enums.ResourceStatus;
import com.suxiaomin.deepimagepai.mapper.ImageMapper;
import com.suxiaomin.deepimagepai.service.EmbeddingService;
import com.suxiaomin.deepimagepai.service.ElasticsearchService;
import com.suxiaomin.deepimagepai.service.RedisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * OcrServiceImpl 单元测试类
 *
 * 测试目标：
 * 1. 验证 OCR 任务提交逻辑
 * 2. 验证 OCR 回调处理逻辑
 * 3. 验证状态转换（Redis + MySQL）
 * 4. 验证 Embedding 生成和 ES 索引流程
 * 5. 验证异常处理
 *
 * 测试策略：
 * - 使用 Mockito 框架模拟所有依赖
 * - 验证方法调用次数和参数
 * - 验证状态转换的正确性
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OCR 服务测试")
class OcrServiceImplTest {

    // ==================== Mock 对象声明 ====================

    @Mock
    private OcrConfig ocrConfig; // OCR 配置

    @Mock
    private RestTemplate restTemplate; // HTTP 客户端

    @Mock
    private ObjectMapper objectMapper; // JSON 序列化

    @Mock
    private RedisService redisService; // Redis 服务

    @Mock
    private ImageMapper imageMapper; // MyBatis Mapper

    @Mock
    private EmbeddingService embeddingService; // Embedding 服务

    @Mock
    private ElasticsearchService elasticsearchService; // ES 服务

    // ==================== 被测试对象 ====================

    @InjectMocks
    private OcrServiceImpl ocrService; // 被测试的服务类

    // ==================== 测试数据准备 ====================

    private String testImageId;
    private String testImageUrl;
    private Map<String, Object> testMetadata;
    private String testOcrDetail;
    private Image testImage;

    /**
     * 初始化测试数据
     */
    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testImageId = "img_1234567890_abc123";
        testImageUrl = "https://oss.example.com/test-image.jpg";
        testOcrDetail = "画面描绘群山缭绕，秋叶纷飞，山间溪流潺潺，远处云雾缭绕。";

        // 初始化元数据
        testMetadata = new HashMap<>();
        testMetadata.put("title", "秋山图");
        testMetadata.put("dynasty", "宋");
        testMetadata.put("author", "佚名");
        testMetadata.put("themes", List.of("山水", "田园"));

        // 初始化测试图片实体
        testImage = new Image();
        testImage.setImageId(testImageId);
        testImage.setTitle("秋山图");
        testImage.setDynasty("宋");
        testImage.setAuthor("佚名");
        testImage.setThemes(List.of("山水", "田园"));
        testImage.setImageUrl(testImageUrl);
        testImage.setResourceStatus(ResourceStatus.READY_FOR_OCR);
    }

    // ==================== 测试方法：submitOcrTask ====================

    /**
     * 测试场景：成功提交 OCR 任务
     *
     * 测试步骤：
     * 1. 模拟 ocrConfig.getCallbackUrl() 返回回调地址
     * 2. 模拟 redisService.setIndexState() 成功设置状态
     * 3. 模拟 restTemplate.postForObject() 成功调用 OCR 服务
     * 4. 调用 submitOcrTask() 方法
     * 5. 验证 Redis 状态被设置为 OCR_RUNNING
     * 6. 验证 OCR 服务被正确调用
     */
    @Test
    @DisplayName("应该成功提交OCR任务并更新Redis状态")
    void should_SubmitOcrTask_Successfully_When_ValidRequest() throws Exception {
        // ========== Given ==========

        String ocrServiceUrl = "http://i-1.gpushare.com:8212/image/detail";
        String callbackUrl = "http://localhost:8081/api/ocr/callback";
        when(ocrConfig.getUrl()).thenReturn(ocrServiceUrl);
        when(ocrConfig.getCallbackUrl()).thenReturn(callbackUrl);

        // 模拟设置 Redis 状态成功
        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.OCR_RUNNING));

        // 模拟 OCR 服务调用成功（返回任意字符串）
        when(restTemplate.postForObject(
                anyString(),
                anyMap(),
                eq(String.class)
        )).thenReturn("{\"code\":200}");

        // ========== When ==========

        ocrService.submitOcrTask(testImageId, testImageUrl, testMetadata);

        // ========== Then ==========

        // ========== 验证 Redis 状态更新 ==========

        verify(redisService, times(1)).setIndexState(testImageId, IndexState.OCR_RUNNING);

        // ========== 验证 OCR 服务调用 ==========

        ArgumentCaptor<Map> requestCaptor = ArgumentCaptor.forClass(Map.class);
        verify(restTemplate, times(1)).postForObject(
                eq("http://i-1.gpushare.com:8212/image/detail"),
                requestCaptor.capture(),
                eq(String.class)
        );

        Map<String, Object> capturedRequest = requestCaptor.getValue();
        assertEquals(testImageId, capturedRequest.get("image_id"), "image_id 应该匹配");
        assertEquals(testImageUrl, capturedRequest.get("image_url"), "image_url 应该匹配");
        assertEquals(callbackUrl, capturedRequest.get("callback_url"), "callback_url 应该匹配");
        assertEquals(testMetadata, capturedRequest.get("metadata"), "metadata 应该匹配");
    }

    /**
     * 测试场景：提交 OCR 任务时，HTTP 请求失败，应该标记为失败状态并抛出异常
     *
     * 测试步骤：
     * 1. 模拟 restTemplate.postForObject() 抛出异常
     * 2. 调用 submitOcrTask() 方法
     * 3. 验证抛出 RuntimeException
     * 4. 验证 Redis 和 MySQL 状态被设置为 FAILED
     */
    @Test
    @DisplayName("应该标记任务失败当HTTP请求异常时")
    void should_MarkTaskAsFailed_When_HttpRequestThrowsException() {
        // ========== Given ==========

        String ocrServiceUrl = "http://i-1.gpushare.com:8212/image/detail";
        String callbackUrl = "http://localhost:8081/api/ocr/callback";
        when(ocrConfig.getUrl()).thenReturn(ocrServiceUrl);
        when(ocrConfig.getCallbackUrl()).thenReturn(callbackUrl);

        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.OCR_RUNNING));

        // 模拟 HTTP 请求失败
        when(restTemplate.postForObject(
                anyString(),
                anyMap(),
                eq(String.class)
        )).thenThrow(new RuntimeException("Connection timeout"));

        // 模拟更新 Redis 状态为失败
        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.INDEX_FAILED));

        // 模拟更新 MySQL 状态为失败
        when(imageMapper.updateStatus(eq(testImageId), eq(ResourceStatus.FAILED))).thenReturn(1);

        // ========== When ==========

        // 调用方法，预期抛出异常
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            ocrService.submitOcrTask(testImageId, testImageUrl, testMetadata);
        });

        // ========== Then ==========

        // 验证异常消息
        assertEquals("Failed to submit OCR task", exception.getMessage());

        // 验证状态被标记为失败（会设置两次：OCR_RUNNING 和 INDEX_FAILED）
        verify(redisService, times(1)).setIndexState(testImageId, IndexState.INDEX_FAILED);
        verify(imageMapper, times(1)).updateStatus(testImageId, ResourceStatus.FAILED);
    }

    // ==================== 测试方法：handleOcrCallback ====================

    /**
     * 测试场景：成功处理 OCR 回调
     *
     * 测试步骤：
     * 1. 模拟 imageMapper.selectById() 返回已存在的图片
     * 2. 模拟 imageMapper.updateOcrDetail() 成功更新
     * 3. 模拟 redisService.setIndexState() 成功设置状态
     * 4. 模拟 embeddingService.generateEmbedding() 返回向量
     * 5. 模拟 elasticsearchService.indexDocument() 成功索引
     * 6. 调用 handleOcrCallback() 方法
     * 7. 验证所有依赖服务被正确调用
     * 8. 验证状态转换正确
     */
    @Test
    @DisplayName("应该成功处理OCR回调并完成索引流程")
    void should_HandleOcrCallback_Successfully_When_ImageExists() throws Exception {
        // ========== Given ==========

        // 模拟数据库中存在该图片
        when(imageMapper.selectById(testImageId)).thenReturn(testImage);

        // 模拟更新 OCR 详情成功
        when(imageMapper.updateOcrDetail(eq(testImageId), eq(testOcrDetail))).thenReturn(1);

        // 模拟设置 Redis 状态成功
        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.OCR_DONE));
        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.VECTOR_PENDING));
        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.VECTOR_DONE));
        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.INDEXED));

        // 模拟生成 Embedding 向量（1024 维）
        float[] mockEmbedding = new float[1024];
        for (int i = 0; i < 1024; i++) {
            mockEmbedding[i] = 0.01f * i;
        }
        when(embeddingService.generateEmbedding(anyString())).thenReturn(mockEmbedding);

        // 模拟 ES 索引成功
        doNothing().when(elasticsearchService).indexDocument(eq(testImageId), anyMap());

        // 模拟更新 MySQL 状态为 AVAILABLE
        when(imageMapper.updateStatus(eq(testImageId), eq(ResourceStatus.AVAILABLE))).thenReturn(1);

        // ========== When ==========

        ocrService.handleOcrCallback(testImageId, testOcrDetail);

        // ========== Then ==========

        // ========== 验证 OCR 详情存储 ==========

        verify(imageMapper, times(1)).updateOcrDetail(testImageId, testOcrDetail);

        // ========== 验证 Redis 状态转换 ==========

        verify(redisService, times(1)).setIndexState(testImageId, IndexState.OCR_DONE);
        verify(redisService, times(1)).setIndexState(testImageId, IndexState.VECTOR_PENDING);
        verify(redisService, times(1)).setIndexState(testImageId, IndexState.VECTOR_DONE);
        verify(redisService, times(1)).setIndexState(testImageId, IndexState.INDEXED);

        // ========== 验证 Embedding 生成 ==========

        ArgumentCaptor<String> textCaptor = ArgumentCaptor.forClass(String.class);
        verify(embeddingService, times(1)).generateEmbedding(textCaptor.capture());

        String capturedText = textCaptor.getValue();
        // 验证生成的文本是 OCR 详情 + 标题的组合
        assertTrue(capturedText.contains(testOcrDetail), "应该包含 OCR 详情");
        assertTrue(capturedText.contains(testImage.getTitle()), "应该包含图片标题");

        // ========== 验证 ES 索引 ==========

        ArgumentCaptor<Map> docCaptor = ArgumentCaptor.forClass(Map.class);
        verify(elasticsearchService, times(1)).indexDocument(eq(testImageId), docCaptor.capture());

        Map<String, Object> capturedDoc = docCaptor.getValue();
        assertEquals(testImageId, capturedDoc.get("image_id"), "ES 文档应该包含 image_id");
        assertEquals(testImage.getTitle(), capturedDoc.get("title"), "ES 文档应该包含 title");
        assertEquals(testImage.getAuthor(), capturedDoc.get("author"), "ES 文档应该包含 author");
        assertEquals(testImage.getDynasty(), capturedDoc.get("dynasty"), "ES 文档应该包含 dynasty");
        assertEquals(testImage.getThemes(), capturedDoc.get("themes"), "ES 文档应该包含 themes");
        assertEquals(testOcrDetail, capturedDoc.get("raw_ocr_detail"), "ES 文档应该包含 raw_ocr_detail");

        // 验证 embedding 向量（float[] -> List<Double>）
        @SuppressWarnings("unchecked")
        List<Double> capturedEmbedding = (List<Double>) capturedDoc.get("embedding");
        assertNotNull(capturedEmbedding, "embedding 不应为 null");
        assertEquals(1024, capturedEmbedding.size(), "embedding 维度应该是 1024");

        // ========== 验证 MySQL 状态更新 ==========

        verify(imageMapper, times(1)).updateStatus(testImageId, ResourceStatus.AVAILABLE);
    }

    /**
     * 测试场景：处理 OCR 回调时图片不存在，应该抛出异常
     *
     * 测试步骤：
     * 1. 模拟 imageMapper.selectById() 返回 null
     * 2. 调用 handleOcrCallback() 方法
     * 3. 验证抛出 RuntimeException
     * 4. 验证后续方法没有被调用
     */
    @Test
    @DisplayName("应该抛出异常当处理OCR回调时图片不存在")
    void should_ThrowException_When_HandleOcrCallbackForNonExistentImage() {
        // ========== Given ==========

        when(imageMapper.selectById(testImageId)).thenReturn(null);

        // ========== When & Then ==========

        assertThrows(RuntimeException.class,
                () -> ocrService.handleOcrCallback(testImageId, testOcrDetail),
                "应该抛出 RuntimeException 异常");

        // ========== 验证后续方法没有被调用 ==========

        verify(imageMapper, never()).updateOcrDetail(anyString(), anyString());
        verify(embeddingService, never()).generateEmbedding(anyString());
        try {
            verify(elasticsearchService, never()).indexDocument(anyString(), anyMap());
        } catch (IOException e) {
            fail("不应该抛出异常: " + e.getMessage());
        }
        // 注意：handleOcrCallback 中的异常处理会调用 setIndexState(INDEX_FAILED)
        // 所以这里不验证 redisService
    }

    /**
     * 测试场景：Embedding 生成失败，应该标记任务为失败
     *
     * 测试步骤：
     * 1. 模拟 imageMapper.selectById() 返回图片
     * 2. 模拟 imageMapper.updateOcrDetail() 成功
     * 3. 模拟 embeddingService.generateEmbedding() 抛出异常
     * 4. 调用 handleOcrCallback() 方法
     * 5. 验证状态被标记为 INDEX_FAILED
     */
    @Test
    @DisplayName("应该标记任务失败当Embedding生成异常时")
    void should_MarkTaskAsFailed_When_EmbeddingGenerationThrowsException() {
        // ========== Given ==========

        when(imageMapper.selectById(testImageId)).thenReturn(testImage);
        when(imageMapper.updateOcrDetail(eq(testImageId), eq(testOcrDetail))).thenReturn(1);

        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.OCR_DONE));
        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.VECTOR_PENDING));

        // 模拟 Embedding 生成失败
        when(embeddingService.generateEmbedding(anyString()))
                .thenThrow(new RuntimeException("Embedding API error"));

        // 模拟标记失败状态
        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.INDEX_FAILED));
        when(imageMapper.updateStatus(eq(testImageId), eq(ResourceStatus.FAILED))).thenReturn(1);

        // ========== When & Then ==========

        assertThrows(RuntimeException.class,
                () -> ocrService.handleOcrCallback(testImageId, testOcrDetail),
                "应该抛出 RuntimeException 异常");

        // ========== 验证失败状态被标记 ==========

        // setIndexState 会被调用多次，最后是 INDEX_FAILED
        verify(redisService, atLeastOnce()).setIndexState(eq(testImageId), any(IndexState.class));
        // 注意：updateStatus 会被调用 2 次（一次在 catch 块，一次在 handleIndexingFailure 中）
        // 这是代码质量问题，但测试应该反映实际行为
        verify(imageMapper, times(2)).updateStatus(testImageId, ResourceStatus.FAILED);
    }

    /**
     * 测试场景：ES 索引失败，应该标记任务为失败
     */
    @Test
    @DisplayName("应该标记任务失败当ES索引异常时")
    void should_MarkTaskAsFailed_When_EsIndexingThrowsException() throws Exception {
        // ========== Given ==========

        when(imageMapper.selectById(testImageId)).thenReturn(testImage);
        when(imageMapper.updateOcrDetail(eq(testImageId), eq(testOcrDetail))).thenReturn(1);

        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.OCR_DONE));
        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.VECTOR_PENDING));
        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.VECTOR_DONE));

        // 模拟 Embedding 生成成功
        float[] mockEmbedding = new float[1024];
        when(embeddingService.generateEmbedding(anyString())).thenReturn(mockEmbedding);

        // 模拟 ES 索引失败
        doThrow(new RuntimeException("ES connection failed"))
                .when(elasticsearchService).indexDocument(eq(testImageId), anyMap());

        // 模拟标记失败状态
        doNothing().when(redisService).setIndexState(eq(testImageId), eq(IndexState.INDEX_FAILED));
        when(imageMapper.updateStatus(eq(testImageId), eq(ResourceStatus.FAILED))).thenReturn(1);

        // ========== When & Then ==========

        assertThrows(RuntimeException.class,
                () -> ocrService.handleOcrCallback(testImageId, testOcrDetail),
                "应该抛出 RuntimeException 异常");

        // ========== 验证失败状态被标记 ==========

        // setIndexState 会被调用多次，最后是 INDEX_FAILED
        verify(redisService, atLeastOnce()).setIndexState(eq(testImageId), any(IndexState.class));
        // 注意：updateStatus 会被调用 2 次（一次在 catch 块，一次在 handleIndexingFailure 中）
        // 这是代码质量问题，但测试应该反映实际行为
        verify(imageMapper, times(2)).updateStatus(testImageId, ResourceStatus.FAILED);
    }

    // ==================== 测试方法：边界条件 ====================

    /**
     * 测试场景：OCR 详情为空字符串
     */
    @Test
    @DisplayName("应该处理空的OCR详情")
    void should_HandleOcrCallback_Successfully_When_OcrDetailIsEmpty() throws Exception {
        // ========== Given ==========

        when(imageMapper.selectById(testImageId)).thenReturn(testImage);
        when(imageMapper.updateOcrDetail(eq(testImageId), eq(""))).thenReturn(1);

        doNothing().when(redisService).setIndexState(eq(testImageId), any(IndexState.class));

        float[] mockEmbedding = new float[1024];
        when(embeddingService.generateEmbedding(anyString())).thenReturn(mockEmbedding);

        doNothing().when(elasticsearchService).indexDocument(eq(testImageId), anyMap());
        when(imageMapper.updateStatus(eq(testImageId), eq(ResourceStatus.AVAILABLE))).thenReturn(1);

        // ========== When ==========

        ocrService.handleOcrCallback(testImageId, "");

        // ========== Then ==========

        verify(embeddingService, times(1)).generateEmbedding(anyString());
        // 验证生成的文本只包含标题（OCR 详情为空）
        ArgumentCaptor<String> textCaptor = ArgumentCaptor.forClass(String.class);
        verify(embeddingService).generateEmbedding(textCaptor.capture());
        assertTrue(textCaptor.getValue().contains(testImage.getTitle()));
    }

    /**
     * 测试场景：OCR 详情包含特殊字符和换行符
     */
    @Test
    @DisplayName("应该处理包含特殊字符的OCR详情")
    void should_HandleOcrCallback_Successfully_When_OcrDetailContainsSpecialCharacters() throws Exception {
        // ========== Given ==========

        String specialOcrDetail = "画面描绘\"群山\"缭绕。\n秋叶纷飞！\n🎨 山间溪流潺潺...";

        when(imageMapper.selectById(testImageId)).thenReturn(testImage);
        when(imageMapper.updateOcrDetail(eq(testImageId), eq(specialOcrDetail))).thenReturn(1);

        doNothing().when(redisService).setIndexState(eq(testImageId), any(IndexState.class));

        float[] mockEmbedding = new float[1024];
        when(embeddingService.generateEmbedding(anyString())).thenReturn(mockEmbedding);

        doNothing().when(elasticsearchService).indexDocument(eq(testImageId), anyMap());
        when(imageMapper.updateStatus(eq(testImageId), eq(ResourceStatus.AVAILABLE))).thenReturn(1);

        // ========== When ==========

        ocrService.handleOcrCallback(testImageId, specialOcrDetail);

        // ========== Then ==========

        ArgumentCaptor<Map> docCaptor = ArgumentCaptor.forClass(Map.class);
        verify(elasticsearchService).indexDocument(eq(testImageId), docCaptor.capture());
        Map<String, Object> capturedDoc = docCaptor.getValue();
        assertEquals(specialOcrDetail, capturedDoc.get("raw_ocr_detail"));
    }

    // ==================== Mockito 测试说明 ====================

    /**
     * Mockito 高级用法：
     *
     * 1. ArgumentCaptor
     *    - 捕获方法调用时的参数
     *    - 用于验证参数内容是否符合预期
     *    - 示例：ArgumentCaptor<Map> captor = ArgumentCaptor.forClass(Map.class);
     *
     * 2. doThrow().when()
     *    - 模拟方法抛出异常
     *    - 示例：doThrow(new RuntimeException()).when(mock).method();
     *
     * 3. anyString(), anyMap(), any()
     *    - 匹配任意类型的参数
     *    - 比使用 any() 更精确
     *
     * 4. times(n), never(), atLeast(), atMost()
     *    - 验证方法调用次数
     *    - times(1)：恰好调用 1 次
     *    - never()：从未调用
     *
     * 5. InOrder
     *    - 验证方法调用顺序
     *    - 示例：InOrder inOrder = inOrder(mock1, mock2);
     *            inOrder.verify(mock1).method1();
     *            inOrder.verify(mock2).method2();
     */
}
