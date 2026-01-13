package com.suxiaomin.deepimagepai.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.suxiaomin.deepimagepai.config.OssConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.net.URL;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * OssServiceImpl 单元测试类
 *
 * 测试目标：
 * 1. 验证 OSS 预签名 URL 生成逻辑
 * 2. 验证对象删除逻辑
 * 3. 验证对象键构建逻辑
 *
 * 测试策略：
 * - 使用 Mockito 模拟阿里云 OSS 客户端
 * - 测试正常流程和异常流程
 * - 验证方法调用和参数传递
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT) // 允许不必要的 stubbing
@DisplayName("OSS 服务测试")
class OssServiceImplTest {

    @Mock
    private OSS ossClient; // 模拟阿里云 OSS 客户端

    @Mock
    private OssConfig ossConfig; // 模拟 OSS 配置

    @InjectMocks
    private OssServiceImpl ossService; // 被测试的服务类

    private String testBucket;
    private String testPathPrefix;

    @BeforeEach
    void setUp() {
        testBucket = "test-bucket";
        testPathPrefix = "deep-image";

        // 模拟配置返回值
        when(ossConfig.getBucket()).thenReturn(testBucket);
        when(ossConfig.getPathPrefix()).thenReturn(testPathPrefix);
    }

    // ==================== 测试方法：generatePresignedUrl ====================

    /**
     * 测试场景：成功生成预签名 URL
     */
    @Test
    @DisplayName("应该成功生成预签名URL")
    void should_GeneratePresignedUrl_Successfully_When_ValidInput() {
        // ========== Given ==========

        String objectKey = "deep-image/test-image.jpg";
        int expiresIn = 3600;
        String expectedUrl = "https://oss.example.com/presigned-url";

        // 模拟 OSS 客户端生成预签名 URL
        try {
            when(ossClient.generatePresignedUrl(eq(testBucket), eq(objectKey), any(Date.class)))
                    .thenReturn(new URL(expectedUrl));
        } catch (Exception e) {
            fail("Failed to create mock URL: " + e.getMessage());
        }

        // ========== When ==========

        String result = ossService.generatePresignedUrl(objectKey, expiresIn);

        // ========== Then ==========

        assertNotNull(result, "返回值不应为空");
        assertEquals(expectedUrl, result, "生成的 URL 应该匹配");

        // 验证 OSS 客户端方法被调用
        verify(ossClient, times(1)).generatePresignedUrl(
                eq(testBucket),
                eq(objectKey),
                any(Date.class)
        );
    }

    /**
     * 测试场景：生成预签名 URL 时发生异常
     */
    @Test
    @DisplayName("应该抛出异常当生成预签名URL失败时")
    void should_ThrowException_When_GeneratePresignedUrlFails() {
        // ========== Given ==========

        String objectKey = "deep-image/test-image.jpg";
        int expiresIn = 3600;

        // 模拟 OSS 客户端抛出异常
        when(ossClient.generatePresignedUrl(eq(testBucket), eq(objectKey), any(Date.class)))
                .thenThrow(new RuntimeException("OSS connection failed"));

        // ========== When & Then ==========

        assertThrows(RuntimeException.class,
                () -> ossService.generatePresignedUrl(objectKey, expiresIn),
                "应该抛出 RuntimeException 异常");
    }

    // ==================== 测试方法：deleteObject ====================

    /**
     * 测试场景：成功删除对象
     */
    @Test
    @DisplayName("应该成功删除对象")
    void should_DeleteObject_Successfully_When_ValidObjectKey() {
        // ========== Given ==========

        String objectKey = "deep-image/test-image.jpg";

        // ========== When ==========

        ossService.deleteObject(objectKey);

        // ========== Then ==========

        // 验证删除方法被调用一次
        verify(ossClient, times(1)).deleteObject(eq(testBucket), eq(objectKey));
    }

    /**
     * 测试场景：删除对象时发生异常
     */
    @Test
    @DisplayName("应该抛出异常当删除对象失败时")
    void should_ThrowException_When_DeleteObjectFails() {
        // ========== Given ==========

        String objectKey = "deep-image/test-image.jpg";

        // 模拟删除操作抛出异常
        doThrow(new RuntimeException("Delete failed"))
                .when(ossClient).deleteObject(eq(testBucket), eq(objectKey));

        // ========== When & Then ==========

        assertThrows(RuntimeException.class,
                () -> ossService.deleteObject(objectKey),
                "应该抛出 RuntimeException 异常");
    }

    // ==================== 测试方法：buildObjectKey ====================

    /**
     * 测试场景：成功构建对象键（路径前缀不带斜杠）
     */
    @Test
    @DisplayName("应该正确构建对象键当路径前缀不带斜杠")
    void should_BuildObjectKey_Successfully_When_PathPrefixWithoutSlash() {
        // ========== Given ==========

        String imageId = "img_1234567890_abc123";
        String filename = "test-image.jpg";
        when(ossConfig.getPathPrefix()).thenReturn("deep-image"); // 不带斜杠

        // ========== When ==========

        String result = ossService.buildObjectKey(imageId, filename);

        // ========== Then ==========

        assertEquals("deep-image/img_1234567890_abc123.jpg", result,
                "对象键格式应该正确");
    }

    /**
     * 测试场景：成功构建对象键（路径前缀带斜杠）
     */
    @Test
    @DisplayName("应该正确构建对象键当路径前缀带斜杠")
    void should_BuildObjectKey_Successfully_When_PathPrefixWithSlash() {
        // ========== Given ==========

        String imageId = "img_1234567890_abc123";
        String filename = "test-image.jpg";
        when(ossConfig.getPathPrefix()).thenReturn("deep-image/"); // 带斜杠

        // ========== When ==========

        String result = ossService.buildObjectKey(imageId, filename);

        // ========== Then ==========

        assertEquals("deep-image/img_1234567890_abc123.jpg", result,
                "对象键格式应该正确，不会重复斜杠");
    }

    /**
     * 测试场景：文件名没有扩展名时使用默认扩展名
     */
    @Test
    @DisplayName("应该使用默认扩展名当文件名没有扩展名")
    void should_UseDefaultExtension_When_FilenameHasNoExtension() {
        // ========== Given ==========

        String imageId = "img_1234567890_abc123";
        String filename = "test-image"; // 没有扩展名
        when(ossConfig.getPathPrefix()).thenReturn("deep-image");

        // ========== When ==========

        String result = ossService.buildObjectKey(imageId, filename);

        // ========== Then ==========

        assertEquals("deep-image/img_1234567890_abc123.jpg", result,
                "应该使用默认扩展名 .jpg");
    }

    /**
     * 测试场景：文件名有多个点时正确提取扩展名
     */
    @Test
    @DisplayName("应该正确提取扩展名当文件名有多个点")
    void should_ExtractExtensionCorrectly_When_FilenameHasMultipleDots() {
        // ========== Given ==========

        String imageId = "img_1234567890_abc123";
        String filename = "test.image.png"; // 有多个点
        when(ossConfig.getPathPrefix()).thenReturn("deep-image");

        // ========== When ==========

        String result = ossService.buildObjectKey(imageId, filename);

        // ========== Then ==========

        assertEquals("deep-image/img_1234567890_abc123.png", result,
                "应该提取最后一个点之后的扩展名");
    }

    /**
     * 测试场景：文件名以点开头时使用默认扩展名
     */
    @Test
    @DisplayName("应该使用默认扩展名当文件名以点开头")
    void should_UseDefaultExtension_When_FilenameStartsWithDot() {
        // ========== Given ==========

        String imageId = "img_1234567890_abc123";
        String filename = ".hidden"; // 以点开头
        when(ossConfig.getPathPrefix()).thenReturn("deep-image");

        // ========== When ==========

        String result = ossService.buildObjectKey(imageId, filename);

        // ========== Then ==========

        assertEquals("deep-image/img_1234567890_abc123.jpg", result,
                "应该使用默认扩展名 .jpg");
    }
}
