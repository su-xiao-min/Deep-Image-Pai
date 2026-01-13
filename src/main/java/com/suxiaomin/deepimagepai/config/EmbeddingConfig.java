package com.suxiaomin.deepimagepai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Embedding API 配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "embedding.api")
public class EmbeddingConfig {

    /**
     * API URL
     */
    private String url;

    /**
     * API Key
     */
    private String key;

    /**
     * 模型名称
     */
    private String model;

    /**
     * 批处理大小
     */
    private int batchSize;

    /**
     * 向量维度
     */
    private int dimension;
}
