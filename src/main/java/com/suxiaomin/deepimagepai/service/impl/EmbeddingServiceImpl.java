package com.suxiaomin.deepimagepai.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.suxiaomin.deepimagepai.config.EmbeddingConfig;
import com.suxiaomin.deepimagepai.exception.EmbeddingException;
import com.suxiaomin.deepimagepai.service.EmbeddingService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Embedding 服务实现类
 */
@Service
@RequiredArgsConstructor
public class EmbeddingServiceImpl implements EmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingServiceImpl.class);
    private final EmbeddingConfig embeddingConfig;
    private final WebClient embeddingWebClient;
    private final ObjectMapper objectMapper;

    @Override
    @Retryable(
            retryFor = {Exception.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public float[] generateEmbedding(String text) {
        long startTime = System.currentTimeMillis();
        try {
            log.info("Generating embedding for text length: {}", text.length());

            // 构建请求对象（使用 Map，让 Jackson 正确序列化）
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", embeddingConfig.getModel());
            requestBody.put("input", List.of(text));

            // 将请求对象序列化为 JSON（Jackson 会自动转义特殊字符）
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            log.debug("Request body: {}", jsonBody);

            // 使用注入的 WebClient 发送请求
            String response = embeddingWebClient.post()
                    .uri("/embeddings")
                    .bodyValue(jsonBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // 解析响应
            JsonNode root = objectMapper.readTree(response);
            JsonNode embeddingNode = root.path("data").get(0).path("embedding");

            float[] embedding = objectMapper.convertValue(embeddingNode, float[].class);

            long duration = System.currentTimeMillis() - startTime;
            log.info("Generated embedding in {} ms, dimension: {}", duration, embedding.length);
            return embedding;

        } catch (JsonProcessingException e) {
            log.error("Failed to serialize request or parse response", e);
            throw new EmbeddingException("JSON processing failed", e);
        } catch (WebClientResponseException e) {
            log.error("Embedding API call failed with status: {}", e.getStatusCode(), e);
            throw new EmbeddingException("Embedding API error: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error generating embedding", e);
            throw new EmbeddingException("Failed to generate embedding after retries", e);
        }
    }

    @Override
    public List<float[]> batchGenerateEmbeddings(List<String> texts) {
        List<float[]> results = new ArrayList<>();
        int batchSize = embeddingConfig.getBatchSize();

        for (int i = 0; i < texts.size(); i += batchSize) {
            int end = Math.min(i + batchSize, texts.size());
            List<String> batch = texts.subList(i, end);
            results.addAll(generateBatch(batch));
        }

        return results;
    }

    @Retryable(
            retryFor = {Exception.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    private List<float[]> generateBatch(List<String> texts) {
        long startTime = System.currentTimeMillis();
        try {
            log.info("Generating embeddings for batch size: {}", texts.size());

            // 构建请求对象（使用 Map，让 Jackson 正确序列化）
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", embeddingConfig.getModel());
            requestBody.put("input", texts);

            // 将请求对象序列化为 JSON
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            log.debug("Request body: {}", jsonBody);

            // 使用注入的 WebClient 发送请求
            String response = embeddingWebClient.post()
                    .uri("/embeddings")
                    .bodyValue(jsonBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // 解析响应
            List<float[]> embeddings = new ArrayList<>();
            JsonNode root = objectMapper.readTree(response);
            JsonNode dataNode = root.path("data");

            for (JsonNode item : dataNode) {
                JsonNode embeddingNode = item.path("embedding");
                float[] embedding = objectMapper.convertValue(embeddingNode, float[].class);
                embeddings.add(embedding);
            }

            long duration = System.currentTimeMillis() - startTime;
            log.info("Generated {} embeddings in {} ms", embeddings.size(), duration);
            return embeddings;

        } catch (JsonProcessingException e) {
            log.error("Failed to serialize request or parse response", e);
            throw new EmbeddingException("JSON processing failed", e);
        } catch (WebClientResponseException e) {
            log.error("Embedding API call failed with status: {}", e.getStatusCode(), e);
            throw new EmbeddingException("Embedding API error: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error generating batch embeddings", e);
            throw new EmbeddingException("Failed to generate batch embeddings after retries", e);
        }
    }
}
