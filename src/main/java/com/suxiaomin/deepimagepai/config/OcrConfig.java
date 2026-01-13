package com.suxiaomin.deepimagepai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * OCR 服务配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "ocr.service")
public class OcrConfig {

    /**
     * OCR 服务 URL
     */
    private String url;

    /**
     * OCR API Key
     */
    private String apiKey;

    /**
     * 回调 URL
     */
    private String callbackUrl;

    /**
     * 超时时间（秒）
     */
    private int timeout;

    /**
     * 重试次数
     */
    private int retryCount;
}
