package com.suxiaomin.deepimagepai.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * RestTemplate 配置类
 */
@Slf4j
@Configuration
public class RestTemplateConfig {

    /**
     * 生产环境：真实的 RestTemplate
     */
    @Bean
    @Profile("prod | default | test")  // 生产环境、默认环境或测试环境
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }


}
