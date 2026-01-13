package com.suxiaomin.deepimagepai.service.impl;

import com.aliyun.oss.HttpMethod;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.aliyun.oss.model.ObjectMetadata;
import com.suxiaomin.deepimagepai.config.OssConfig;
import com.suxiaomin.deepimagepai.service.OssService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.util.Date;

/**
 * OSS 服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OssServiceImpl implements OssService {

    private final OSS ossClient;
    private final OssConfig ossConfig;

    @Override
    public String generatePresignedUrl(String objectKey, int expiresIn) {
        return generatePresignedUrl(objectKey, expiresIn, null);
    }

    @Override
    public String generatePresignedUrl(String objectKey, int expiresIn, String contentType) {
        try {
            Date expiration = new Date(System.currentTimeMillis() + expiresIn * 1000L);

            // 使用 GeneratePresignedUrlRequest 来指定 HTTP 方法为 PUT
            GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(ossConfig.getBucket(), objectKey);
            request.setMethod(HttpMethod.PUT);  // 关键：指定为 PUT 方法
            request.setExpiration(expiration);

            // 如果指定了 content-type，则添加到请求中（用于签名计算）
            if (contentType != null && !contentType.isEmpty()) {
                request.setContentType(contentType);
            }

            URL url = ossClient.generatePresignedUrl(request);
            log.info("Generated presigned URL for objectKey: {}, expires in: {} seconds, contentType: {}",
                    objectKey, expiresIn, contentType);
            return url.toString();
        } catch (Exception e) {
            log.error("Error generating presigned URL for objectKey: {}", objectKey, e);
            throw new RuntimeException("Failed to generate presigned URL", e);
        }
    }

    @Override
    public String generateFinalUrl(String objectKey) {
        try {
            // 构建最终的访问URL
            // 格式：https://{bucket}.{endpoint}/{objectKey}
            String endpoint = ossConfig.getEndpoint();
            String bucket = ossConfig.getBucket();

            // 移除 endpoint 中的协议前缀（如果有）
            if (endpoint.startsWith("http://")) {
                endpoint = endpoint.substring(7);
            } else if (endpoint.startsWith("https://")) {
                endpoint = endpoint.substring(8);
            }

            // 构建完整URL
            String finalUrl = "https://" + bucket + "." + endpoint + "/" + objectKey;
            log.info("Generated final URL for objectKey: {}", objectKey);
            return finalUrl;
        } catch (Exception e) {
            log.error("Error generating final URL for objectKey: {}", objectKey, e);
            throw new RuntimeException("Failed to generate final URL", e);
        }
    }

    @Override
    public void deleteObject(String objectKey) {
        try {
            ossClient.deleteObject(ossConfig.getBucket(), objectKey);
            log.info("Deleted object: {}", objectKey);
        } catch (Exception e) {
            log.error("Error deleting object: {}", objectKey, e);
            throw new RuntimeException("Failed to delete object", e);
        }
    }

    @Override
    public String buildObjectKey(String imageId, String filename) {
        // 格式：deep-image/img_xxx.jpg
        String pathPrefix = ossConfig.getPathPrefix();
        if (pathPrefix.endsWith("/")) {
            return pathPrefix + imageId + getFileExtension(filename);
        } else {
            return pathPrefix + "/" + imageId + getFileExtension(filename);
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex);
        }
        return ".jpg"; // 默认扩展名
    }
}
