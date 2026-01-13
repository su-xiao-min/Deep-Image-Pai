package com.suxiaomin.deepimagepai.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suxiaomin.deepimagepai.config.OcrConfig;
import com.suxiaomin.deepimagepai.entity.Image;
import com.suxiaomin.deepimagepai.enums.IndexState;
import com.suxiaomin.deepimagepai.enums.ResourceStatus;
import com.suxiaomin.deepimagepai.mapper.ImageMapper;
import com.suxiaomin.deepimagepai.service.EmbeddingService;
import com.suxiaomin.deepimagepai.service.ElasticsearchService;
import com.suxiaomin.deepimagepai.service.OcrService;
import com.suxiaomin.deepimagepai.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * OCR 服务实现类（已简化，去掉异步）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OcrServiceImpl implements OcrService {

    private final OcrConfig ocrConfig;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final RedisService redisService;
    private final ImageMapper imageMapper;
    private final EmbeddingService embeddingService;
    private final ElasticsearchService elasticsearchService;

    @Override
    public void submitOcrTask(String imageId, String imageUrl, Map<String, Object> metadata) {
        try {
            log.info("Submitting OCR task for imageId: {}", imageId);

            // 更新 Redis 状态
            redisService.setIndexState(imageId, IndexState.OCR_RUNNING);

            // 构建 OCR 请求
            Map<String, Object> request = new HashMap<>();
            request.put("image_id", imageId);
            request.put("image_url", imageUrl);
            request.put("metadata", metadata);
            request.put("callback_url", ocrConfig.getCallbackUrl());

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-API-Key", ocrConfig.getApiKey());

            // 创建请求实体
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(request, headers);

            // 调用 OCR 服务（不等待结果）
            restTemplate.postForObject(ocrConfig.getUrl(), requestEntity, String.class);

            log.info("OCR task submitted successfully for imageId: {}", imageId);

        } catch (Exception e) {
            log.error("Error submitting OCR task for imageId: {}", imageId, e);

            // 更新 Redis 和 MySQL 状态
            redisService.setIndexState(imageId, IndexState.INDEX_FAILED);
            imageMapper.updateStatus(imageId, ResourceStatus.FAILED);

            throw new RuntimeException("Failed to submit OCR task", e);
        }
    }

    @Override
    public void handleOcrCallback(String imageId, String detail) {
        try {
            log.info("Processing OCR callback for imageId: {}", imageId);
            log.info("OCR detail length: {}", detail.length());

            // 检查图片是否存在
            Image image = imageMapper.selectById(imageId);
            if (image == null) {
                log.warn("Image not found for imageId: {}", imageId);
                throw new RuntimeException("Image not found: " + imageId);
            }

            // 1. 存储 OCR 结果到 MySQL
            imageMapper.updateOcrDetail(imageId, detail);
            log.info("OCR detail stored successfully for imageId: {}", imageId);

            // 2. 更新 Redis 状态
            redisService.setIndexState(imageId, IndexState.OCR_DONE);
            log.info("Redis state updated to OCR_DONE for imageId: {}", imageId);

            // 3. 先更新状态为 AVAILABLE，确保OCR结果可见
            imageMapper.updateStatus(imageId, ResourceStatus.AVAILABLE);
            log.info("Image status updated to AVAILABLE for imageId: {}", imageId);

            // 4. 触发后续流程：Embedding 生成 → ES 索引（异步处理）
            processEmbeddingAndIndexing(image, detail);

            log.info("OCR callback processed successfully for imageId: {}", imageId);

        } catch (Exception e) {
            log.error("Error processing OCR callback for imageId: {}", imageId, e);
            
            // 确保即使后续流程失败，OCR结果仍可见
            try {
                imageMapper.updateStatus(imageId, ResourceStatus.AVAILABLE);
                log.info("Image status updated to AVAILABLE despite error for imageId: {}", imageId);
            } catch (Exception updateEx) {
                log.error("Failed to update status to AVAILABLE for imageId: {}", imageId, updateEx);
            }
            
            redisService.setIndexState(imageId, IndexState.INDEX_FAILED);
            throw new RuntimeException("Failed to process OCR callback", e);
        }
    }

    /**
     * 处理 Embedding 生成和 ES 索引
     */
    private void processEmbeddingAndIndexing(Image image, String ocrDetail) {
        String imageId = image.getImageId();

        try {
            // 1. 生成 Embedding
            redisService.setIndexState(imageId, IndexState.VECTOR_PENDING);
            float[] embedding = generateEmbedding(image, ocrDetail);
            redisService.setIndexState(imageId, IndexState.VECTOR_DONE);

            // 2. 索引到 Elasticsearch
            indexToElasticsearch(image, ocrDetail, embedding);
            redisService.setIndexState(imageId, IndexState.INDEXED);

            // 3. 更新 MySQL 状态
            imageMapper.updateStatus(imageId, ResourceStatus.AVAILABLE);

            log.info("Image processing completed successfully for imageId: {}", imageId);

        } catch (Exception e) {
            log.error("Error processing embedding and indexing for imageId: {}", imageId, e);
            handleIndexingFailure(imageId, e);
        }
    }

    /**
     * 生成 Embedding 向量
     *
     * @param image    图片对象
     * @param ocrDetail OCR 详情
     * @return 向量数组
     */
    private float[] generateEmbedding(Image image, String ocrDetail) {
        log.info("Starting embedding generation for imageId: {}", image.getImageId());

        // 组合 OCR 详情和标题
        String textToEmbed = (ocrDetail != null ? ocrDetail : "") + " " + image.getTitle();
        float[] embedding = embeddingService.generateEmbedding(textToEmbed);

        log.info("Embedding generated for imageId: {}, dimension: {}",
                image.getImageId(), embedding.length);

        return embedding;
    }

    /**
     * 构建 Elasticsearch 文档
     *
     * @param image    图片对象
     * @param ocrDetail OCR 详情
     * @param embedding 向量数组
     * @return ES 文档 Map
     */
    private Map<String, Object> buildEsDocument(Image image, String ocrDetail, float[] embedding) {
        Map<String, Object> doc = new HashMap<>();
        doc.put("image_id", image.getImageId());
        doc.put("title", image.getTitle());
        doc.put("author", image.getAuthor() != null ? image.getAuthor() : "");
        doc.put("dynasty", image.getDynasty() != null ? image.getDynasty() : "");
        doc.put("themes", image.getThemes() != null ? image.getThemes() : new ArrayList<String>());
        doc.put("raw_ocr_detail", ocrDetail != null ? ocrDetail : "");

        // 将 float[] 转换为 List<Double>
        List<Double> embeddingList = new ArrayList<>();
        for (float v : embedding) {
            embeddingList.add((double) v);
        }
        doc.put("embedding", embeddingList);

        doc.put("created_at", image.getCreatedAt());

        return doc;
    }

    /**
     * 索引文档到 Elasticsearch
     *
     * @param image    图片对象
     * @param ocrDetail OCR 详情
     * @param embedding 向量数组
     * @throws IOException ES 索引异常
     */
    private void indexToElasticsearch(Image image, String ocrDetail, float[] embedding) throws IOException {
        Map<String, Object> doc = buildEsDocument(image, ocrDetail, embedding);
        elasticsearchService.indexDocument(image.getImageId(), doc);
        log.info("Document indexed for imageId: {}", image.getImageId());
    }

    /**
     * 处理索引失败
     *
     * @param imageId 图片 ID
     * @param e       异常
     */
    private void handleIndexingFailure(String imageId, Exception e) {
        redisService.setIndexState(imageId, IndexState.INDEX_FAILED);
        // 保留OCR结果，状态仍为AVAILABLE
        // imageMapper.updateStatus(imageId, ResourceStatus.FAILED);
        log.warn("Indexing failed for imageId: {}, but OCR result is still available", imageId);
        throw new RuntimeException("Failed to process embedding and indexing", e);
    }
}
