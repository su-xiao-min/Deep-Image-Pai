package com.suxiaomin.deepimagepai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Elasticsearch 配置属性类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "elasticsearch")
public class ElasticsearchConfig {

    /**
     * Elasticsearch 主机地址
     */
    private String host = "localhost";

    /**
     * Elasticsearch 端口
     */
    private int port = 9200;

    /**
     * 协议（http 或 https）
     */
    private String scheme = "http";

    /**
     * 用户名（可选，开发环境可以为空）
     */
    private String username;

    /**
     * 密码（可选，开发环境可以为空）
     */
    private String password;

    /**
     * KNN 检索配置
     */
    private Knn knn = new Knn();

    /**
     * 获取完整的 ES 地址
     */
    public String getHostUrl() {
        return scheme + "://" + host + ":" + port;
    }

    /**
     * KNN 检索配置类
     */
    @Data
    public static class Knn {
        /**
         * KNN 检索的候选集大小
         * 从索引中选取的候选文档数量，会影响检索精度和性能
         * 应该大于k值，通常是k值的10-100倍
         */
        private int numCandidates = 100;

        /**
         * 默认的 K 值（返回最近邻的数量）
         */
        private int defaultK = 10;

        /**
         * 混合检索时的 K 值
         */
        private int hybridK = 10;
    }
}
