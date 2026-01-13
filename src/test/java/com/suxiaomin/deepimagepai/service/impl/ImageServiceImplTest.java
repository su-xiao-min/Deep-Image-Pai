package com.suxiaomin.deepimagepai.service.impl;

import com.suxiaomin.deepimagepai.dto.request.MetadataRequest;
import com.suxiaomin.deepimagepai.dto.request.PresignRequest;
import com.suxiaomin.deepimagepai.dto.response.ImageDetailResponse;
import com.suxiaomin.deepimagepai.dto.response.ImageListResponse;
import com.suxiaomin.deepimagepai.dto.response.PresignResponse;
import com.suxiaomin.deepimagepai.entity.Image;
import com.suxiaomin.deepimagepai.enums.IndexState;
import com.suxiaomin.deepimagepai.enums.ResourceStatus;
import com.suxiaomin.deepimagepai.exception.ResourceNotFoundException;
import com.suxiaomin.deepimagepai.mapper.ImageMapper;
import com.suxiaomin.deepimagepai.service.OcrService;
import com.suxiaomin.deepimagepai.service.OssService;
import com.suxiaomin.deepimagepai.service.RedisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ImageServiceImpl 单元测试类
 *
 * 测试目标：
 * 1. 验证业务逻辑的正确性
 * 2. 验证与依赖服务的交互
 * 3. 验证异常处理
 * 4. 验证状态转换
 *
 * 测试策略：
 * - 使用 Mockito 框架进行依赖模拟
 * - 使用 @Mock 注解创建模拟对象
 * - 使用 @InjectMocks 注解自动注入依赖
 * - 测试方法命名规范：should_期望行为_when_测试条件
 */
@ExtendWith(MockitoExtension.class) // 启用 Mockito 扩展，支持 @Mock 和 @InjectMocks 注解
@DisplayName("图片服务测试") // 测试类的显示名称
class ImageServiceImplTest {

    // ==================== Mock 对象声明 ====================

    /**
     * @Mock 注解：
     * 1. 创建一个模拟对象（Mock Object）
     * 2. 该对象是真实对象的替身，可以预设行为
     * 3. 可以验证方法调用次数、参数等
     * 4. Mockito 会在运行时自动创建这些对象
     */

    @Mock
    private ImageMapper imageMapper; // 模拟 MyBatis Mapper，用于数据库操作

    @Mock
    private OssService ossService; // 模拟 OSS 服务，用于对象存储操作

    @Mock
    private OcrService ocrService; // 模拟 OCR 服务，用于图像识别

    @Mock
    private RedisService redisService; // 模拟 Redis 服务，用于缓存和状态管理

    // ==================== 被测试对象 ====================

    /**
     * @InjectMocks 注解：
     * 1. 自动将 @Mock 标注的对象注入到被测试的对象中
     * 2. 会调用构造函数或 setter 方法进行注入
     * 3. 被测试对象是真实对象，不是模拟对象
     */
    @InjectMocks
    private ImageServiceImpl imageService; // 被测试的服务类

    // ==================== 测试数据准备 ====================

    private PresignRequest presignRequest;
    private MetadataRequest metadataRequest;
    private Image testImage;

    /**
     * @BeforeEach 注解：
     * 1. 在每个测试方法执行前运行
     * 2. 用于初始化测试数据
     * 3. 保证每个测试方法的独立性
     */
    @BeforeEach
    void setUp() {
        // 初始化预签名请求对象
        presignRequest = new PresignRequest();
        presignRequest.setFilename("test-image.jpg");
        presignRequest.setContentType("image/jpeg");

        // 初始化元数据请求对象
        metadataRequest = new MetadataRequest();
        metadataRequest.setImageId("img_1234567890_abc123");
        metadataRequest.setUrl("https://oss.example.com/test-image.jpg");
        metadataRequest.setTitle("秋山图");
        metadataRequest.setDynasty("宋");
        metadataRequest.setAuthor("佚名");
        metadataRequest.setThemes(List.of("山水", "田园"));

        // 初始化测试图片实体
        testImage = new Image();
        testImage.setImageId("img_1234567890_abc123");
        testImage.setTitle("秋山图");
        testImage.setDynasty("宋");
        testImage.setAuthor("佚名");
        testImage.setThemes(List.of("山水", "田园"));
        testImage.setImageUrl("https://oss.example.com/test-image.jpg");
        testImage.setResourceStatus(ResourceStatus.UPLOADED_NO_METADATA);
    }

    // ==================== 测试方法：generatePresignedUrl ====================

    /**
     * 测试场景：成功生成预签名 URL
     *
     * 测试步骤：
     * 1. 模拟 ossService.buildObjectKey() 返回对象键
     * 2. 模拟 ossService.generatePresignedUrl() 返回预签名 URL
     * 3. 模拟 imageMapper.insert() 成功插入
     * 4. 调用 generatePresignedUrl() 方法
     * 5. 验证返回值
     * 6. 验证方法调用
     */
    @Test
    @DisplayName("应该成功生成预签名URL")
    void should_GeneratePresignedUrl_Successfully_When_ValidRequest() {
        // ========== Given（准备测试数据） ==========

        String expectedObjectKey = "deep-image/img_1234567890_abc123/test-image.jpg";
        String expectedUploadUrl = "https://oss.example.com/presigned-url";

        // 当调用 ossService.buildObjectKey() 时，返回预期的对象键
        when(ossService.buildObjectKey(anyString(), eq("test-image.jpg")))
                .thenReturn(expectedObjectKey);

        // 当调用 ossService.generatePresignedUrl() 时，返回预签名 URL
        when(ossService.generatePresignedUrl(eq(expectedObjectKey), eq(3600)))
                .thenReturn(expectedUploadUrl);

        // 模拟 imageMapper.insert() 成功插入，返回 1（表示插入 1 条记录）
        when(imageMapper.insert(any(Image.class))).thenReturn(1);

        // ========== When（执行被测试方法） ==========

        PresignResponse response = imageService.generatePresignedUrl(presignRequest);

        // ========== Then（验证结果） ==========

        // 1. 验证返回值不为 null
        assertNotNull(response, "返回值不应为空");

        // 2. 验证 imageId 格式正确（以 img_ 开头）
        assertTrue(response.getImageId().startsWith("img_"), "imageId 应该以 'img_' 开头");

        // 3. 验证上传 URL 不为空
        assertEquals(expectedUploadUrl, response.getUploadUrl(), "上传 URL 应该匹配");

        // 4. 验证过期时间正确（3600 秒）
        assertEquals(3600, response.getExpiresIn(), "过期时间应该是 3600 秒");

        // ========== 验证方法调用 ==========

        // 验证 ossService.buildObjectKey() 被调用一次
        verify(ossService, times(1)).buildObjectKey(anyString(), eq("test-image.jpg"));

        // 验证 ossService.generatePresignedUrl() 被调用一次
        verify(ossService, times(1)).generatePresignedUrl(eq(expectedObjectKey), eq(3600));

        // 验证 imageMapper.insert() 被调用一次
        verify(imageMapper, times(1)).insert(any(Image.class));

        // ========== 验证插入的数据 ==========

        // 使用 ArgumentCaptor 捕获传入的参数
        ArgumentCaptor<Image> imageCaptor = ArgumentCaptor.forClass(Image.class);
        verify(imageMapper).insert(imageCaptor.capture());

        Image capturedImage = imageCaptor.getValue();
        assertEquals(ResourceStatus.CREATED, capturedImage.getResourceStatus(),
                "初始状态应该是 CREATED");
        assertNull(capturedImage.getTitle(), "初始 title 应该为 null");
    }

    // ==================== 测试方法：confirmUpload ====================

    /**
     * 测试场景：成功确认上传
     *
     * 测试步骤：
     * 1. 模拟 imageMapper.selectById() 返回已存在的图片
     * 2. 模拟 imageMapper.updateStatus() 成功更新
     * 3. 调用 confirmUpload() 方法
     * 4. 验证状态更新
     */
    @Test
    @DisplayName("应该成功确认上传并更新状态")
    void should_ConfirmUpload_Successfully_When_ImageExists() {
        // ========== Given ==========

        String imageId = "img_1234567890_abc123";

        // 模拟数据库中存在该图片
        when(imageMapper.selectById(imageId)).thenReturn(testImage);

        // 模拟更新状态成功，返回 1（表示更新 1 条记录）
        when(imageMapper.updateStatus(eq(imageId), eq(ResourceStatus.UPLOADED_NO_METADATA)))
                .thenReturn(1);

        // ========== When ==========

        imageService.confirmUpload(imageId);

        // ========== Then ==========

        // 验证 selectById 被调用一次
        verify(imageMapper, times(1)).selectById(imageId);

        // 验证 updateStatus 被调用一次，且状态正确
        verify(imageMapper, times(1)).updateStatus(imageId,
                ResourceStatus.UPLOADED_NO_METADATA);
    }

    /**
     * 测试场景：确认不存在的图片上传，应该抛出异常
     *
     * 测试步骤：
     * 1. 模拟 imageMapper.selectById() 返回 null（图片不存在）
     * 2. 调用 confirmUpload() 方法
     * 3. 验证抛出 ResourceNotFoundException 异常
     */
    @Test
    @DisplayName("应该抛出异常当图片不存在时")
    void should_ThrowException_When_ConfirmUploadForNonExistentImage() {
        // ========== Given ==========

        String imageId = "non_existent_image_id";

        // 模拟数据库中不存在该图片
        when(imageMapper.selectById(imageId)).thenReturn(null);

        // ========== When & Then ==========

        // 验证抛出 ResourceNotFoundException 异常
        assertThrows(ResourceNotFoundException.class, () -> imageService.confirmUpload(imageId),
                "应该抛出 ResourceNotFoundException 异常");

        // 验证 updateStatus 没有被调用（因为图片不存在）
        verify(imageMapper, never()).updateStatus(anyString(), any());
    }

    // ==================== 测试方法：submitMetadata ====================

    /**
     * 测试场景：成功提交元数据
     *
     * 测试步骤：
     * 1. 模拟 imageMapper.selectById() 返回已存在的图片
     * 2. 模拟 imageMapper.updateById() 成功更新
     * 3. 模拟 redisService.setIndexState() 成功设置
     * 4. 模拟 ocrService.submitOcrTask() 成功调用
     * 5. 调用 submitMetadata() 方法
     * 6. 验证所有依赖服务被正确调用
     */
    @Test
    @DisplayName("应该成功提交元数据并触发OCR任务")
    void should_SubmitMetadata_Successfully_When_ValidMetadata() throws Exception {
        // ========== Given ==========

        // 模拟数据库中存在该图片
        when(imageMapper.selectById(metadataRequest.getImageId())).thenReturn(testImage);

        // 模拟更新成功，返回 1（表示更新 1 条记录）
        when(imageMapper.updateById(any(Image.class))).thenReturn(1);

        // 模拟设置 Redis 状态成功
        doNothing().when(redisService).setIndexState(eq(metadataRequest.getImageId()),
                eq(IndexState.OCR_RUNNING));

        // 模拟 OCR 任务提交成功（void 方法，不需要返回值）
        doNothing().when(ocrService).submitOcrTask(
                eq(metadataRequest.getImageId()),
                eq(metadataRequest.getUrl()),
                any(Map.class)
        );

        // ========== When ==========

        imageService.submitMetadata(metadataRequest);

        // ========== Then ==========

        // ========== 验证数据库更新 ==========

        verify(imageMapper, times(1)).selectById(metadataRequest.getImageId());

        ArgumentCaptor<Image> imageCaptor = ArgumentCaptor.forClass(Image.class);
        verify(imageMapper, times(1)).updateById(imageCaptor.capture());

        Image updatedImage = imageCaptor.getValue();
        assertEquals(metadataRequest.getTitle(), updatedImage.getTitle(), "标题应该被更新");
        assertEquals(metadataRequest.getDynasty(), updatedImage.getDynasty(), "朝代应该被更新");
        assertEquals(metadataRequest.getAuthor(), updatedImage.getAuthor(), "作者应该被更新");
        assertEquals(metadataRequest.getThemes(), updatedImage.getThemes(), "主题应该被更新");
        assertEquals(metadataRequest.getUrl(), updatedImage.getImageUrl(), "URL 应该被更新");
        assertEquals(ResourceStatus.READY_FOR_OCR, updatedImage.getResourceStatus(),
                "状态应该更新为 READY_FOR_OCR");

        // ========== 验证 Redis 状态更新 ==========

        verify(redisService, times(1)).setIndexState(
                metadataRequest.getImageId(),
                IndexState.OCR_RUNNING
        );

        // ========== 验证 OCR 任务提交 ==========

        ArgumentCaptor<Map> metadataCaptor = ArgumentCaptor.forClass(Map.class);
        verify(ocrService, times(1)).submitOcrTask(
                eq(metadataRequest.getImageId()),
                eq(metadataRequest.getUrl()),
                metadataCaptor.capture()
        );

        Map capturedMetadata = metadataCaptor.getValue();
        assertEquals(metadataRequest.getTitle(), capturedMetadata.get("title"),
                "OCR metadata 应该包含 title");
        assertEquals(metadataRequest.getDynasty(), capturedMetadata.get("dynasty"),
                "OCR metadata 应该包含 dynasty");
    }

    /**
     * 测试场景：提交元数据时图片不存在，应该抛出异常
     */
    @Test
    @DisplayName("应该抛出异常当提交元数据时图片不存在")
    void should_ThrowException_When_SubmitMetadataForNonExistentImage() {
        // ========== Given ==========

        when(imageMapper.selectById(metadataRequest.getImageId())).thenReturn(null);

        // ========== When & Then ==========

        assertThrows(ResourceNotFoundException.class,
                () -> imageService.submitMetadata(metadataRequest),
                "应该抛出 ResourceNotFoundException 异常");

        // 验证后续方法没有被调用
        verify(imageMapper, never()).updateById(any(Image.class));
        verify(redisService, never()).setIndexState(anyString(), any(IndexState.class));
        verify(ocrService, never()).submitOcrTask(anyString(), anyString(), any(Map.class));
    }

    /**
     * 测试场景：提交元数据时标题为空，应该抛出异常
     */
    @Test
    @DisplayName("应该抛出异常当标题为空时")
    void should_ThrowException_When_SubmitMetadataWithEmptyTitle() {
        // ========== Given ==========

        metadataRequest.setTitle(""); // 设置空标题
        when(imageMapper.selectById(metadataRequest.getImageId())).thenReturn(testImage);

        // ========== When & Then ==========

        assertThrows(IllegalArgumentException.class,
                () -> imageService.submitMetadata(metadataRequest),
                "应该抛出 IllegalArgumentException 异常");

        // 验证 updateById 没有被调用
        verify(imageMapper, never()).updateById(any(Image.class));
    }

    // ==================== 测试方法：getImageDetail ====================

    /**
     * 测试场景：成功获取图片详情
     */
    @Test
    @DisplayName("应该成功获取图片详情")
    void should_GetImageDetail_Successfully_When_ImageExists() {
        // ========== Given ==========

        String imageId = "img_1234567890_abc123";
        when(imageMapper.selectById(imageId)).thenReturn(testImage);

        // ========== When ==========

        ImageDetailResponse response = imageService.getImageDetail(imageId);

        // ========== Then ==========

        assertNotNull(response, "返回值不应为空");
        assertEquals(testImage.getImageId(), response.getImageId(), "imageId 应该匹配");
        assertEquals(testImage.getTitle(), response.getTitle(), "title 应该匹配");
        assertEquals(testImage.getDynasty(), response.getDynasty(), "dynasty 应该匹配");
        assertEquals(testImage.getAuthor(), response.getAuthor(), "author 应该匹配");
        assertEquals(testImage.getThemes(), response.getThemes(), "themes 应该匹配");
        assertEquals(testImage.getImageUrl(), response.getImageUrl(), "imageUrl 应该匹配");
        assertEquals(testImage.getResourceStatus(), response.getResourceStatus(),
                "resourceStatus 应该匹配");

        verify(imageMapper, times(1)).selectById(imageId);
    }

    /**
     * 测试场景：获取不存在图片的详情，应该抛出异常
     */
    @Test
    @DisplayName("应该抛出异常当获取不存在图片的详情")
    void should_ThrowException_When_GetDetailForNonExistentImage() {
        // ========== Given ==========

        String imageId = "non_existent_image_id";
        when(imageMapper.selectById(imageId)).thenReturn(null);

        // ========== When & Then ==========

        assertThrows(ResourceNotFoundException.class,
                () -> imageService.getImageDetail(imageId),
                "应该抛出 ResourceNotFoundException 异常");
    }

    // ==================== 测试方法：listImages ====================

    /**
     * 测试场景：成功获取图片列表
     */
    @Test
    @DisplayName("应该成功获取图片列表")
    void should_ListImages_Successfully_When_ValidRequest() {
        // ========== Given ==========

        int page = 1;
        int size = 10;
        ResourceStatus status = ResourceStatus.AVAILABLE;

        // 准备测试数据列表
        Image image1 = new Image();
        image1.setImageId("img_001");
        image1.setTitle("图片1");
        image1.setResourceStatus(ResourceStatus.AVAILABLE);

        Image image2 = new Image();
        image2.setImageId("img_002");
        image2.setTitle("图片2");
        image2.setResourceStatus(ResourceStatus.AVAILABLE);

        List<Image> mockImages = List.of(image1, image2);

        // 模拟查询结果
        when(imageMapper.selectByPageAndStatus(status, 0, size)).thenReturn(mockImages);

        // ========== When ==========

        ImageListResponse responses = imageService.listImages(page, size, status);

        // ========== Then ==========

        assertNotNull(responses, "返回值不应为空");
        assertEquals(2, responses.getResults().size(), "应该返回 2 条记录");
        assertEquals("img_001", responses.getResults().get(0).getImageId(), "第一张图片的 imageId 应该匹配");
        assertEquals("img_002", responses.getResults().get(1).getImageId(), "第二张图片的 imageId 应该匹配");

        // 验证查询参数正确：offset = (page - 1) * size = 0
        verify(imageMapper, times(1)).selectByPageAndStatus(status, 0, size);
    }

    /**
     * 测试场景：获取第二页图片列表
     */
    @Test
    @DisplayName("应该正确计算分页偏移量")
    void should_CalculateOffsetCorrectly_When_ListingSecondPage() {
        // ========== Given ==========

        int page = 2;
        int size = 10;
        ResourceStatus status = ResourceStatus.AVAILABLE;
        int expectedOffset = (page - 1) * size; // 10

        when(imageMapper.selectByPageAndStatus(status, expectedOffset, size))
                .thenReturn(List.of());

        // ========== When ==========

        imageService.listImages(page, size, status);

        // ========== Then ==========

        // 验证 offset 计算正确：(2 - 1) * 10 = 10
        verify(imageMapper, times(1)).selectByPageAndStatus(status, 10, size);
    }

    /**
     * 测试场景：获取空列表
     */
    @Test
    @DisplayName("应该返回空列表当没有符合条件的图片")
    void should_ReturnEmptyList_When_NoImagesMatchCriteria() {
        // ========== Given ==========

        int page = 1;
        int size = 10;
        ResourceStatus status = ResourceStatus.DELETED;

        when(imageMapper.selectByPageAndStatus(status, 0, size)).thenReturn(List.of());

        // ========== When ==========

        ImageListResponse responses = imageService.listImages(page, size, status);

        // ========== Then ==========

        assertNotNull(responses, "返回值不应为空");
        assertTrue(responses.getResults().isEmpty(), "应该返回空列表");
    }

    // ==================== Mockito 注解说明 ====================

    /**
     * Mockito 常用注解和方法总结：
     *
     * 1. @Mock
     *    - 创建模拟对象
     *    - 必须配合 @ExtendWith(MockitoExtension.class) 使用
     *
     * 2. @InjectMocks
     *    - 自动注入 @Mock 对象到被测试对象
     *    - 会通过构造函数或 setter 方法注入
     *
     * 3. when().thenReturn()
     *    - 设置模拟方法的返回值
     *    - 示例：when(mockService.method()).thenReturn(value)
     *
     * 4. doNothing().when()
     *    - 设置 void 方法不做任何操作
     *    - 示例：doNothing().when(mockService).voidMethod()
     *
     * 5. verify()
     *    - 验证方法是否被调用
     *    - 示例：verify(mockService, times(1)).method()
     *
     * 6. ArgumentCaptor
     *    - 捕获方法调用时的参数
     *    - 用于验证传入的参数是否符合预期
     *
     * 7. any(), eq()
     *    - any()：匹配任意值
     *    - eq()：精确匹配某个值
     *
     * 8. times(), never()
     *    - times(n)：验证方法被调用 n 次
     *    - never()：验证方法从未被调用
     */
}