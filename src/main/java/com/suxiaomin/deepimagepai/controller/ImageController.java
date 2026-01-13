package com.suxiaomin.deepimagepai.controller;

import com.suxiaomin.deepimagepai.dto.request.MetadataRequest;
import com.suxiaomin.deepimagepai.dto.request.PresignRequest;
import com.suxiaomin.deepimagepai.dto.request.UploadConfirmRequest;
import com.suxiaomin.deepimagepai.dto.response.ApiResponse;
import com.suxiaomin.deepimagepai.dto.response.ImageDetailResponse;
import com.suxiaomin.deepimagepai.dto.response.ImageListResponse;
import com.suxiaomin.deepimagepai.dto.response.PresignResponse;
import com.suxiaomin.deepimagepai.enums.ResourceStatus;
import com.suxiaomin.deepimagepai.service.ImageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 图像管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/image")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;

    /**
     * 获取 OSS 预签名 URL
     * POST /api/image/presign
     */
    @PostMapping("/presign")
    public ApiResponse<PresignResponse> generatePresignedUrl(@Valid @RequestBody PresignRequest request) {
        log.info("Received presign request for filename: {}", request.getFilename());
        PresignResponse response = imageService.generatePresignedUrl(request);
        return ApiResponse.success(response);
    }

    /**
     * 确认上传
     * POST /api/image/upload-confirm
     */
    @PostMapping("/upload-confirm")
    public ApiResponse<Void> confirmUpload(@Valid @RequestBody UploadConfirmRequest request) {
        log.info("Received upload confirm for imageId: {}", request.getImageId());
        imageService.confirmUpload(request.getImageId());
        return ApiResponse.success("Upload confirmed successfully", null);
    }

    /**
     * 提交元数据
     * POST /api/image/metadata
     */
    @PostMapping("/metadata")
    public ApiResponse<Void> submitMetadata(@Valid @RequestBody MetadataRequest request) {
        log.info("Received metadata submission for imageId: {}", request.getImageId());
        imageService.submitMetadata(request);
        return ApiResponse.success("Metadata submitted successfully", null);
    }

    /**
     * 获取图像详情
     * GET /api/image/{image_id}
     */
    @GetMapping("/{image_id}")
    public ApiResponse<ImageDetailResponse> getImageDetail(@PathVariable("image_id") String imageId) {
        log.info("Received request for image detail: {}", imageId);
        ImageDetailResponse response = imageService.getImageDetail(imageId);
        return ApiResponse.success(response);
    }

    /**
     * 获取图像列表
     * GET /api/image/list?page=1&size=10&status=AVAILABLE
     */
    @GetMapping("/list")
    public ApiResponse<ImageListResponse> listImages(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "status", required = false) ResourceStatus status) {
        log.info("Received request to list images: page={}, size={}, status={}", page, size, status);
        ImageListResponse response = imageService.listImages(page, size, status);
        return ApiResponse.success(response);
    }
}
