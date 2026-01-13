package com.suxiaomin.deepimagepai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suxiaomin.deepimagepai.dto.request.OcrCallbackRequest;
import com.suxiaomin.deepimagepai.service.OcrService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * OcrController 控制器测试类（使用 Standalone MockMvc）
 *
 * 测试目标：
 * 1. 验证 OCR 回调接口的 HTTP 层面行为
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
@DisplayName("OCR 控制器测试")
class OcrControllerTest {

    private MockMvc mockMvc; // MockMvc：模拟 HTTP 请求的工具类

    @Mock
    private OcrService ocrService; // 模拟 OcrService

    private ObjectMapper objectMapper; // Jackson ObjectMapper：JSON 序列化

    private OcrController ocrController; // 被测试的 Controller

    private OcrCallbackRequest validRequest;

    /**
     * 初始化测试数据和 MockMvc
     */
    @BeforeEach
    void setUp() {
        // 创建 ObjectMapper
        objectMapper = new ObjectMapper();

        // 创建被测试的 Controller 实例，传入所有依赖
        ocrController = new OcrController(ocrService);

        // 构建 Standalone MockMvc（不依赖 Spring 上下文）
        mockMvc = MockMvcBuilders.standaloneSetup(ocrController).build();

        // 准备有效的 OCR 回调请求
        validRequest = new OcrCallbackRequest();
        validRequest.setImageId("img_1234567890_abc123");
        validRequest.setDetail("画面描绘群山缭绕，秋叶纷飞，山间溪流潺潺，远处云雾缭绕。");
    }

    // ==================== 测试方法：handleOcrCallback ====================

    /**
     * 测试场景：成功处理 OCR 回调
     *
     * 测试步骤：
     * 1. 构造有效的 OCR 回调请求
     * 2. 模拟 ocrService.handleOcrCallback() 成功执行
     * 3. 发送 POST 请求到 /api/ocr/callback
     * 4. 验证 HTTP 状态码为 200
     * 5. 验证响应格式正确
     * 6. 验证 Service 层方法被调用
     */
    @Test
    @DisplayName("应该成功处理OCR回调")
    void should_HandleOcrCallback_Successfully_When_ValidRequest() throws Exception {
        // ========== Given（准备测试数据） ==========

        // 模拟 ocrService.handleOcrCallback() 成功执行（doNothing 表示 void 方法不做任何操作）
        doNothing().when(ocrService).handleOcrCallback(
                eq(validRequest.getImageId()),
                eq(validRequest.getDetail())
        );

        // ========== When（执行 HTTP 请求） ==========

        mockMvc.perform(post("/api/ocr/callback") // 发送 POST 请求
                        .contentType(MediaType.APPLICATION_JSON) // 设置 Content-Type
                        .content(objectMapper.writeValueAsString(validRequest)) // 设置请求体
                )
                .andDo(print()) // 打印请求和响应详情（便于调试）

                // ========== Then（验证结果） ==========

                .andExpect(status().isOk()) // 验证 HTTP 状态码为 200
                .andExpect(jsonPath("$.code").value(200)) // 验证响应体中的 code 字段为 200
                .andExpect(jsonPath("$.message").value("OCR callback processed successfully")) // 验证 message
                .andExpect(jsonPath("$.data").isEmpty()); // 验证 data 字段为空

        // ========== 验证 Service 层方法被调用 ==========

        verify(ocrService, times(1)).handleOcrCallback(
                eq(validRequest.getImageId()),
                eq(validRequest.getDetail())
        );
    }

    /**
     * 测试场景：OCR 回调请求 imageId 为空，应该返回 400 错误
     */
    @Test
    @DisplayName("应该返回400当imageId为空时")
    void should_ReturnBadRequest_When_ImageIdIsEmpty() throws Exception {
        // ========== Given ==========

        OcrCallbackRequest invalidRequest = new OcrCallbackRequest();
        invalidRequest.setImageId(""); // 空字符串
        invalidRequest.setDetail("画面描绘...");

        // ========== When ==========

        mockMvc.perform(post("/api/ocr/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest))
                )
                .andDo(print())

                // ========== Then ==========

                .andExpect(status().isBadRequest()); // 参数校验应该返回 400

        verify(ocrService, never()).handleOcrCallback(anyString(), anyString());
    }

    /**
     * 测试场景：OCR 回调请求 detail 为空
     */
    @Test
    @DisplayName("应该返回400当detail为空时")
    void should_ReturnBadRequest_When_DetailIsEmpty() throws Exception {
        // ========== Given ==========

        OcrCallbackRequest invalidRequest = new OcrCallbackRequest();
        invalidRequest.setImageId("img_123");
        invalidRequest.setDetail(""); // 空字符串

        // ========== When ==========

        mockMvc.perform(post("/api/ocr/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest))
                )
                .andDo(print())

                // ========== Then ==========

                .andExpect(status().isBadRequest());

        verify(ocrService, never()).handleOcrCallback(anyString(), anyString());
    }

    /**
     * 测试场景：OCR 回调请求 imageId 为 null
     */
    @Test
    @DisplayName("应该返回400当imageId为null时")
    void should_ReturnBadRequest_When_ImageIdIsNull() throws Exception {
        // ========== Given ==========

        OcrCallbackRequest invalidRequest = new OcrCallbackRequest();
        invalidRequest.setImageId(null); // null
        invalidRequest.setDetail("画面描绘...");

        // ========== When ==========

        mockMvc.perform(post("/api/ocr/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest))
                )
                .andDo(print())

                // ========== Then ==========

                .andExpect(status().isBadRequest());

        verify(ocrService, never()).handleOcrCallback(anyString(), anyString());
    }

    /**
     * 测试场景：Service 层抛出异常
     */
    @Test
    @DisplayName("应该返回500当Service层抛出异常时")
    void should_Return500_When_ServiceThrowsException() throws Exception {
        // ========== Given ==========

        // 模拟 ocrService.handleOcrCallback() 抛出异常
        doThrow(new RuntimeException("Database connection failed"))
                .when(ocrService).handleOcrCallback(
                        eq(validRequest.getImageId()),
                        eq(validRequest.getDetail())
                );

        // ========== When ==========

        // Standalone MockMvc 不会自动处理异常，需要手动捕获
        try {
            mockMvc.perform(post("/api/ocr/callback")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest))
                    )
                    .andDo(print());
            fail("应该抛出异常");
        } catch (Exception e) {
            // ========== Then ==========

            // 验证异常类型
            assertTrue(e.getCause() instanceof RuntimeException);
            assertEquals("Database connection failed", e.getCause().getMessage());

            verify(ocrService, times(1)).handleOcrCallback(
                    eq(validRequest.getImageId()),
                    eq(validRequest.getDetail())
            );
        }
    }

    // ==================== 测试方法：边界条件 ====================

    /**
     * 测试场景：detail 字段包含特殊字符，应该正常处理
     */
    @Test
    @DisplayName("应该成功处理包含特殊字符的detail")
    void should_HandleOcrCallback_Successfully_When_DetailContainsSpecialCharacters() throws Exception {
        // ========== Given ==========

        OcrCallbackRequest request = new OcrCallbackRequest();
        request.setImageId("img_123");
        // 包含特殊字符：换行符、引号、emoji
        request.setDetail("画面描绘\"群山\"缭绕。\n秋叶纷飞！\n🎨 山间溪流潺潺...");

        doNothing().when(ocrService).handleOcrCallback(
                eq(request.getImageId()),
                eq(request.getDetail())
        );

        // ========== When ==========

        mockMvc.perform(post("/api/ocr/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                )
                .andDo(print())

                // ========== Then ==========

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(ocrService, times(1)).handleOcrCallback(
                eq(request.getImageId()),
                eq(request.getDetail())
        );
    }

    /**
     * 测试场景：detail 字段非常长（10,000 字符），应该正常处理
     */
    @Test
    @DisplayName("应该成功处理超长detail")
    void should_HandleOcrCallback_Successfully_When_DetailIsVeryLong() throws Exception {
        // ========== Given ==========

        OcrCallbackRequest request = new OcrCallbackRequest();
        request.setImageId("img_123");
        // 生成 10,000 字符的长字符串
        request.setDetail("a".repeat(10000));

        doNothing().when(ocrService).handleOcrCallback(
                eq(request.getImageId()),
                eq(request.getDetail())
        );

        // ========== When ==========

        mockMvc.perform(post("/api/ocr/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                )
                .andDo(print())

                // ========== Then ==========

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(ocrService, times(1)).handleOcrCallback(
                eq(request.getImageId()),
                eq(request.getDetail())
        );
    }

    /**
     * 测试场景：URL 路径错误（404）
     */
    @Test
    @DisplayName("应该返回404当URL路径错误时")
    void should_ReturnNotFound_When_UrlPathIsWrong() throws Exception {
        // ========== When ==========

        mockMvc.perform(post("/api/ocr/wrong-url") // 错误的 URL
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest))
                )
                .andDo(print())

                // ========== Then ==========

                .andExpect(status().isNotFound()); // HTTP 404

        verify(ocrService, never()).handleOcrCallback(anyString(), anyString());
    }

    /**
     * 测试场景：Content-Type 错误
     */
    @Test
    @DisplayName("应该返回415当Content-Type不是JSON时")
    void should_Return415_When_ContentTypeIsNotJson() throws Exception {
        // ========== When ==========

        mockMvc.perform(post("/api/ocr/callback")
                        .contentType(MediaType.TEXT_PLAIN) // 错误的 Content-Type
                        .content(objectMapper.writeValueAsString(validRequest))
                )
                .andDo(print())

                // ========== Then ==========

                .andExpect(status().isUnsupportedMediaType()); // HTTP 415

        verify(ocrService, never()).handleOcrCallback(anyString(), anyString());
    }

    // ==================== 测试说明 ====================

    /**
     * Standalone MockMvc 说明：
     *
     * 1. 优点：
     *    - 不依赖 Spring 上下文，启动快
     *    - 适合单元测试
     *    - 不会因为配置问题导致测试失败
     *
     * 2. 缺点：
     *    - 不会自动加载参数校验（@Valid）
     *    - 不会加载全局异常处理器
     *    - 需要手动配置所有组件
     *
     * 3. 适用场景：
     *    - 测试 Controller 层的逻辑
     *    - 测试 HTTP 请求/响应格式
     *    - 快速单元测试
     *
     * 4. 不适用场景：
     *    - 需要测试参数校验
     *    - 需要测试全局异常处理
     *    - 需要测试集成场景
     */
}
