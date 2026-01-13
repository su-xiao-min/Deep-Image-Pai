package com.suxiaomin.deepimagepai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suxiaomin.deepimagepai.dto.request.MetadataRequest;
import com.suxiaomin.deepimagepai.dto.request.PresignRequest;
import com.suxiaomin.deepimagepai.dto.request.UploadConfirmRequest;
import com.suxiaomin.deepimagepai.dto.response.*;
import com.suxiaomin.deepimagepai.enums.ResourceStatus;
import com.suxiaomin.deepimagepai.service.ImageService;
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
 * ImageController 控制器测试类
 * 
 * 测试目标：
 * 1. 验证图片管理接口的 HTTP 层面行为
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
@DisplayName("图片控制器测试")
class ImageControllerTest {

    private MockMvc mockMvc;
    
    @Mock
    private ImageService imageService;
    
    private ObjectMapper objectMapper;
    private ImageController imageController;
    
    private PresignRequest validPresignRequest;
    private UploadConfirmRequest validUploadConfirmRequest;
    private MetadataRequest validMetadataRequest;
    
    @BeforeEach
    void setUp() {
        // 创建被测试的 Controller 实例
        imageController = new ImageController(imageService);
        
        // 创建 ObjectMapper
        objectMapper = new ObjectMapper();
        
        // 构建 Standalone MockMvc
        mockMvc = MockMvcBuilders.standaloneSetup(imageController).build();
        
        // 准备测试数据
        validPresignRequest = new PresignRequest();
        validPresignRequest.setFilename("test.jpg");
        validPresignRequest.setContentType("image/jpeg");
        
        validUploadConfirmRequest = new UploadConfirmRequest();
        validUploadConfirmRequest.setImageId("img_1234567890_abc123");
        
        validMetadataRequest = new MetadataRequest();
        validMetadataRequest.setImageId("img_1234567890_abc123");
        validMetadataRequest.setTitle("测试图片");
        validMetadataRequest.setDynasty("宋");
        validMetadataRequest.setAuthor("佚名");
        validMetadataRequest.setThemes(Collections.singletonList("山水"));
        validMetadataRequest.setUrl("https://oss.example.com/test.jpg");
    }
    
    // ==================== 测试方法：generatePresignedUrl ====================
    
    @Test
    @DisplayName("应该成功生成预签名URL")
    void should_GeneratePresignedUrl_Successfully_When_ValidRequest() throws Exception {
        // ========== Given ==========
        PresignResponse mockResponse = new PresignResponse();
        mockResponse.setImageId("img_1234567890_abc123");
        mockResponse.setUploadUrl("https://oss.example.com/presigned-url");
        mockResponse.setExpiresIn(3600);
        
        when(imageService.generatePresignedUrl(any(PresignRequest.class)))
                .thenReturn(mockResponse);
        
        // ========== When & Then ==========
        mockMvc.perform(post("/api/image/presign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validPresignRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.image_id").value("img_1234567890_abc123"))
                .andExpect(jsonPath("$.data.upload_url").value("https://oss.example.com/presigned-url"))
                .andExpect(jsonPath("$.data.expires_in").value(3600));
        
        verify(imageService, times(1)).generatePresignedUrl(any(PresignRequest.class));
    }
    
    @Test
    @DisplayName("应该返回400当presign请求缺少filename")
    void should_ReturnBadRequest_When_PresignRequestMissingFilename() throws Exception {
        // ========== Given ==========
        PresignRequest invalidRequest = new PresignRequest();
        invalidRequest.setContentType("image/jpeg");
        
        // ========== When & Then ==========
        mockMvc.perform(post("/api/image/presign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        
        verify(imageService, never()).generatePresignedUrl(any(PresignRequest.class));
    }
    
    // ==================== 测试方法：confirmUpload ====================
    
    @Test
    @DisplayName("应该成功确认上传")
    void should_ConfirmUpload_Successfully_When_ValidRequest() throws Exception {
        // ========== Given ==========
        doNothing().when(imageService).confirmUpload(anyString());
        
        // ========== When & Then ==========
        mockMvc.perform(post("/api/image/upload-confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validUploadConfirmRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Upload confirmed successfully"));
        
        verify(imageService, times(1)).confirmUpload(eq("img_1234567890_abc123"));
    }
    
    @Test
    @DisplayName("应该返回400当confirm请求缺少imageId")
    void should_ReturnBadRequest_When_ConfirmRequestMissingImageId() throws Exception {
        // ========== Given ==========
        UploadConfirmRequest invalidRequest = new UploadConfirmRequest();
        
        // ========== When & Then ==========
        mockMvc.perform(post("/api/image/upload-confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        
        verify(imageService, never()).confirmUpload(anyString());
    }
    
    // ==================== 测试方法：submitMetadata ====================
    
    @Test
    @DisplayName("应该成功提交元数据")
    void should_SubmitMetadata_Successfully_When_ValidRequest() throws Exception {
        // ========== Given ==========
        doNothing().when(imageService).submitMetadata(any(MetadataRequest.class));
        
        // ========== When & Then ==========
        mockMvc.perform(post("/api/image/metadata")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validMetadataRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Metadata submitted successfully"));
        
        verify(imageService, times(1)).submitMetadata(any(MetadataRequest.class));
    }
    
    @Test
    @DisplayName("应该返回400当metadata请求缺少title")
    void should_ReturnBadRequest_When_MetadataRequestMissingTitle() throws Exception {
        // ========== Given ==========
        MetadataRequest invalidRequest = new MetadataRequest();
        invalidRequest.setImageId("img_1234567890_abc123");
        invalidRequest.setDynasty("宋");
        invalidRequest.setAuthor("佚名");
        invalidRequest.setThemes(Collections.singletonList("山水"));
        invalidRequest.setUrl("https://oss.example.com/test.jpg");
        
        // ========== When & Then ==========
        mockMvc.perform(post("/api/image/metadata")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        
        verify(imageService, never()).submitMetadata(any(MetadataRequest.class));
    }
    
    // ==================== 测试方法：getImageDetail ====================
    
    @Test
    @DisplayName("应该成功获取图片详情")
    void should_GetImageDetail_Successfully_When_ImageExists() throws Exception {
        // ========== Given ==========
        ImageDetailResponse mockResponse = new ImageDetailResponse();
        mockResponse.setImageId("img_1234567890_abc123");
        mockResponse.setTitle("测试图片");
        mockResponse.setDynasty("宋");
        mockResponse.setAuthor("佚名");
        mockResponse.setThemes(Collections.singletonList("山水"));
        mockResponse.setImageUrl("https://oss.example.com/test.jpg");
        mockResponse.setResourceStatus(ResourceStatus.AVAILABLE);
        
        when(imageService.getImageDetail(anyString())).thenReturn(mockResponse);
        
        // ========== When & Then ==========
        mockMvc.perform(get("/api/image/img_1234567890_abc123"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.image_id").value("img_1234567890_abc123"))
                .andExpect(jsonPath("$.data.title").value("测试图片"));
        
        verify(imageService, times(1)).getImageDetail(eq("img_1234567890_abc123"));
    }
    
    @Test
    @DisplayName("应该返回500当获取图片详情时Service抛出异常")
    void should_Return500_When_GetImageDetailServiceThrowsException() throws Exception {
        // ========== Given ==========
        when(imageService.getImageDetail(anyString())).thenThrow(new RuntimeException("Database error"));
        
        // ========== When & Then ==========
        try {
            mockMvc.perform(get("/api/image/img_1234567890_abc123"))
                    .andDo(print());
            assertTrue(false, "应该抛出异常");
        } catch (Exception e) {
            assertTrue(e.getCause() instanceof RuntimeException);
            assertEquals("Database error", e.getCause().getMessage());
            
            verify(imageService, times(1)).getImageDetail(eq("img_1234567890_abc123"));
        }
    }
    
    // ==================== 测试方法：listImages ====================
    
    @Test
    @DisplayName("应该成功获取图片列表")
    void should_ListImages_Successfully_When_ValidRequest() throws Exception {
        // ========== Given ==========
        ImageListResponse mockResponse = new ImageListResponse();
        mockResponse.setTotal(1L);
        mockResponse.setPage(1);
        mockResponse.setSize(10);
        mockResponse.setResults(Collections.emptyList());
        
        when(imageService.listImages(anyInt(), anyInt(), any())).thenReturn(mockResponse);
        
        // ========== When & Then ==========
        mockMvc.perform(get("/api/image/list")
                        .param("page", "1")
                        .param("size", "10"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.results").isEmpty());
        
        verify(imageService, times(1)).listImages(eq(1), eq(10), isNull());
    }
    
    @Test
    @DisplayName("应该成功获取指定状态的图片列表")
    void should_ListImages_Successfully_When_StatusIsSpecified() throws Exception {
        // ========== Given ==========
        ImageListResponse mockResponse = new ImageListResponse();
        mockResponse.setTotal(0L);
        mockResponse.setPage(1);
        mockResponse.setSize(10);
        mockResponse.setResults(Collections.emptyList());
        
        when(imageService.listImages(anyInt(), anyInt(), any(ResourceStatus.class))).thenReturn(mockResponse);
        
        // ========== When & Then ==========
        mockMvc.perform(get("/api/image/list")
                        .param("page", "1")
                        .param("size", "10")
                        .param("status", "AVAILABLE"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
        
        verify(imageService, times(1)).listImages(eq(1), eq(10), eq(ResourceStatus.AVAILABLE));
    }
    
    // ==================== 测试方法：边界条件 ====================
    
    @Test
    @DisplayName("应该成功处理超大文件名的presign请求")
    void should_HandlePresignRequest_Successfully_When_FilenameIsVeryLong() throws Exception {
        // ========== Given ==========
        PresignRequest largeFilenameRequest = new PresignRequest();
        largeFilenameRequest.setFilename("a".repeat(500) + ".jpg");
        largeFilenameRequest.setContentType("image/jpeg");
        
        PresignResponse mockResponse = new PresignResponse();
        mockResponse.setImageId("img_1234567890_abc123");
        mockResponse.setUploadUrl("https://oss.example.com/presigned-url");
        mockResponse.setExpiresIn(3600);
        
        when(imageService.generatePresignedUrl(any(PresignRequest.class)))
                .thenReturn(mockResponse);
        
        // ========== When & Then ==========
        mockMvc.perform(post("/api/image/presign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(largeFilenameRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
        
        verify(imageService, times(1)).generatePresignedUrl(any(PresignRequest.class));
    }
    
    @Test
    @DisplayName("应该返回415当Content-Type不是JSON时")
    void should_Return415_When_ContentTypeIsNotJson() throws Exception {
        // ========== When & Then ==========
        mockMvc.perform(post("/api/image/presign")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("{\"filename\":\"test.jpg\"}"))
                .andDo(print())
                .andExpect(status().isUnsupportedMediaType());
        
        verify(imageService, never()).generatePresignedUrl(any(PresignRequest.class));
    }
}