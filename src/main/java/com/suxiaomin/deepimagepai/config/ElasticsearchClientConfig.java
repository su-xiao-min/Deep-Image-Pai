package com.suxiaomin.deepimagepai.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import org.apache.http.HttpHost;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Elasticsearch Client 配置类
 * 使用新的 Java API Client（Elasticsearch 8.x）
 */
@Configuration
@RequiredArgsConstructor
public class ElasticsearchClientConfig {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchClientConfig.class);
    private final ElasticsearchConfig elasticsearchConfig;

    /**
     * 创建 Elasticsearch Client
     */
    @Bean
    public ElasticsearchClient elasticsearchClient() {
        log.info("初始化 Elasticsearch Client: {}", elasticsearchConfig.getHostUrl());

        // 创建 RestClient
        RestClientBuilder builder = RestClient.builder(
                        new HttpHost(
                                elasticsearchConfig.getHost(),
                                elasticsearchConfig.getPort(),
                                elasticsearchConfig.getScheme()
                        )
                );

        // 只有在配置了用户名和密码时才添加认证
        // 检查是否使用默认值，如果使用默认值则不添加认证（开发环境）
        boolean hasAuthConfig = elasticsearchConfig.getUsername() != null
                && !elasticsearchConfig.getUsername().isEmpty()
                && elasticsearchConfig.getPassword() != null
                && !elasticsearchConfig.getPassword().isEmpty();

        if (hasAuthConfig) {
            log.info("使用认证模式连接 Elasticsearch");
            CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(
                    AuthScope.ANY,
                    new UsernamePasswordCredentials(
                            elasticsearchConfig.getUsername(),
                            elasticsearchConfig.getPassword()
                    )
            );

            builder.setHttpClientConfigCallback(httpClientBuilder ->
                    httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider)
            );
        } else {
            log.info("使用无认证模式连接 Elasticsearch（开发环境）");
        }

        RestClient restClient = builder.build();

        // 创建配置好的 ObjectMapper，支持 Java 8 日期时间类型
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // 创建传输层，使用配置好的 ObjectMapper
        RestClientTransport transport = new RestClientTransport(
                restClient,
                new JacksonJsonpMapper(mapper)
        );

        // 创建 ElasticsearchClient
        ElasticsearchClient client = new ElasticsearchClient(transport);

        log.info("Elasticsearch Client 初始化完成");
        return client;
    }
}
