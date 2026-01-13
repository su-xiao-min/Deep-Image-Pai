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
import com.suxiaomin.deepimagepai.service.ImageService;
import com.suxiaomin.deepimagepai.service.OcrService;
import com.suxiaomin.deepimagepai.service.OssService;
import com.suxiaomin.deepimagepai.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Image 服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImageServiceImpl implements ImageService {

    private final ImageMapper imageMapper;
    private final OssService ossService;
    private final OcrService ocrService;
    private final RedisService redisService;
    private static final int PRESIGN_URL_EXPIRES_IN = 3600; // 1 hour

    @Override
    @Transactional
    public PresignResponse generatePresignedUrl(PresignRequest request) {
        log.info("Generating presigned URL for filename: {}", request.getFilename());

        // 生成唯一的 image_id
        String imageId = generateImageId();

        // 构建对象键
        String objectKey = ossService.buildObjectKey(imageId, request.getFilename());

        // 生成预签名 URL（传递 content-type 以确保签名正确）
        String uploadUrl = ossService.generatePresignedUrl(objectKey, PRESIGN_URL_EXPIRES_IN, request.getContentType());

        // 生成最终的访问URL（非预签名）
        String finalUrl = ossService.generateFinalUrl(objectKey);

        // 插入 MySQL 记录（初始状态：CREATED）
        Image image = new Image();
        image.setImageId(imageId);
        image.setImageUrl(finalUrl); // 设置最终访问URL
        image.setTitle(null); // 初始为 NULL，提交元数据时必须提供
        image.setResourceStatus(ResourceStatus.CREATED);
        imageMapper.insert(image);

        log.info("Generated presigned URL for imageId: {}", imageId);

        return new PresignResponse(imageId, uploadUrl, PRESIGN_URL_EXPIRES_IN);
    }

    @Override
    @Transactional
    public void confirmUpload(String imageId) {
        log.info("Confirming upload for imageId: {}", imageId);

        Image image = imageMapper.selectById(imageId);
        if (image == null) {
            throw new ResourceNotFoundException("Image not found: " + imageId);
        }

        // 更新状态为 UPLOADED_NO_METADATA
        imageMapper.updateStatus(imageId, ResourceStatus.UPLOADED_NO_METADATA);

        log.info("Upload confirmed for imageId: {}", imageId);
    }

    @Override
    @Transactional
    public void submitMetadata(MetadataRequest request) {
        log.info("Submitting metadata for imageId: {}", request.getImageId());

        Image image = imageMapper.selectById(request.getImageId());
        if (image == null) {
            throw new ResourceNotFoundException("Image not found: " + request.getImageId());
        }

        // 校验 title 必填
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Title is required");
        }

        // 更新 MySQL 记录
        image.setTitle(request.getTitle());
        image.setDynasty(request.getDynasty());
        image.setAuthor(request.getAuthor());
        image.setThemes(request.getThemes());
        image.setImageUrl(request.getUrl());
        image.setResourceStatus(ResourceStatus.READY_FOR_OCR);
        imageMapper.updateById(image);

        // 更新 Redis 状态
        redisService.setIndexState(request.getImageId(), IndexState.OCR_RUNNING);

        // 调用 OCR 服务
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("title", request.getTitle());
        metadata.put("dynasty", request.getDynasty());

        // 提交 OCR 任务（不阻塞等待结果）
        ocrService.submitOcrTask(
                request.getImageId(),
                request.getUrl(),
                metadata
        );

        log.info("Metadata submitted successfully for imageId: {}, OCR task started", request.getImageId());

        // 注意：这里不阻塞等待 OCR 完成
        // OCR 回调会异步处理后续流程
    }

    @Override
    public ImageDetailResponse getImageDetail(String imageId) {
        log.info("Getting image detail for imageId: {}", imageId);

        Image image = imageMapper.selectById(imageId);
        if (image == null) {
            throw new ResourceNotFoundException("Image not found: " + imageId);
        }

        return toDetailResponse(image);
    }

    @Override
    public ImageListResponse listImages(int page, int size, ResourceStatus status) {
        log.info("Listing images: page={}, size={}, status={}", page, size, status);

        int offset = (page - 1) * size;
        List<Image> images = imageMapper.selectByPageAndStatus(status, offset, size);

        // 查询总数
        long total = imageMapper.countByStatus(status);

        // 转换为响应对象
        List<ImageDetailResponse> results = images.stream()
                .map(this::toDetailResponse)
                .toList();

        return new ImageListResponse(total, page, size, results);
    }

    /**
     * 生成唯一的 image_id
     */
    private String generateImageId() {
        long timestamp = System.currentTimeMillis() / 1000;
        String random = UUID.randomUUID().toString().substring(0, 8);
        return "img_" + timestamp + "_" + random;
    }

    /**
     * 转换为详情响应
     */
    private ImageDetailResponse toDetailResponse(Image image) {
        return new ImageDetailResponse(
                image.getImageId(),
                image.getTitle(),
                image.getDynasty(),
                image.getAuthor(),
                image.getThemes(),
                image.getImageUrl(),
                image.getResourceStatus(),
                image.getRawOcrDetail(),
                image.getCreatedAt(),
                image.getUpdatedAt()
        );
    }
}
