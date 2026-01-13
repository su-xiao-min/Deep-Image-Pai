package com.suxiaomin.deepimagepai.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * WebClient 配置类
 * 用于创建单例 WebClient Bean，避免重复创建 HTTP 客户端
 */
@Configuration
@RequiredArgsConstructor
public class WebClientConfig {

    private final EmbeddingConfig embeddingConfig;

    /**
     * 创建通用的 WebClient Builder
     */
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    /**
     * 创建 Embedding API 专用的 WebClient
     * 预配置了 baseURL、认证头和内容类型
     */
    @Bean
    public WebClient embeddingWebClient() {
        return WebClient.builder()
                .baseUrl(embeddingConfig.getUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + embeddingConfig.getKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
