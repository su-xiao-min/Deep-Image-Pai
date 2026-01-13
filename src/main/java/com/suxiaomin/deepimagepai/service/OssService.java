package com.suxiaomin.deepimagepai.service;

import java.net.URL;

/**
 * OSS 服务接口
 */
public interface OssService {

    /**
     * 生成预签名 URL
     *
     * @param objectKey 对象键（文件名）
     * @param expiresIn 过期时间（秒）
     * @return 预签名 URL
     */
    String generatePresignedUrl(String objectKey, int expiresIn);

    /**
     * 生成预签名 URL（用于上传）
     *
     * @param objectKey 对象键（文件名）
     * @param expiresIn 过期时间（秒）
     * @param contentType 内容类型（如 image/jpeg）
     * @return 预签名 URL
     */
    String generatePresignedUrl(String objectKey, int expiresIn, String contentType);

    /**
     * 生成最终的访问URL（非预签名，公开访问或通过CDN）
     *
     * @param objectKey 对象键（文件名）
     * @return 最终访问URL
     */
    String generateFinalUrl(String objectKey);

    /**
     * 删除文件
     *
     * @param objectKey 对象键（文件名）
     */
    void deleteObject(String objectKey);

    /**
     * 获取完整的对象键
     *
     * @param imageId 图片 ID
     * @param filename 文件名
     * @return 对象键
     */
    String buildObjectKey(String imageId, String filename);
}
