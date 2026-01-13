package com.suxiaomin.deepimagepai.config;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.CredentialsProvider;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.common.comm.SignVersion;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 阿里云 OSS 配置类
 */
@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "aliyun.oss")
public class OssConfig {

    /**
     * Access Key ID
     */
    private String accessKeyId;

    /**
     * Access Key Secret
     */
    private String accessKeySecret;

    /**
     * Bucket 名称
     */
    private String bucket;

    /**
     * Endpoint (格式: oss-cn-wuhan-lr.aliyuncs.com，不带协议前缀)
     */
    private String endpoint;

    /**
     * Region (格式: cn-wuhan-lr)
     */
    private String region;

    /**
     * 路径前缀
     */
    private String pathPrefix;

    /**
     * 创建 OSS 客户端
     * 使用 V4 签名版本（阿里云推荐）
     */
    @Bean
    public OSS ossClient() {
        log.info("Initializing OSS client with endpoint: {}, region: {}", endpoint, region);

        // 创建凭证提供者
        CredentialsProvider credentialsProvider = new DefaultCredentialProvider(accessKeyId, accessKeySecret);

        // 创建客户端配置
        ClientBuilderConfiguration config = new ClientBuilderConfiguration();
        config.setSignatureVersion(SignVersion.V4);  // 使用 V4 签名版本
        config.setRequestTimeoutEnabled(true);
        config.setRequestTimeout(10000);  // 10秒超时
        config.setConnectionRequestTimeout(10000);

        // 构建 OSS 客户端（必须指定 region）
        OSS ossClient = OSSClientBuilder.create()
                .endpoint(endpoint)
                .credentialsProvider(credentialsProvider)
                .clientConfiguration(config)
                .region(region)
                .build();

        log.info("OSS client initialized successfully with V4 signature");
        return ossClient;
    }
}
