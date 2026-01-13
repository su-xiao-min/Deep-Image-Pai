package com.suxiaomin.deepimagepai.service;

import com.suxiaomin.deepimagepai.dto.request.MetadataRequest;
import com.suxiaomin.deepimagepai.dto.request.PresignRequest;
import com.suxiaomin.deepimagepai.dto.response.ImageDetailResponse;
import com.suxiaomin.deepimagepai.dto.response.ImageListResponse;
import com.suxiaomin.deepimagepai.dto.response.PresignResponse;
import com.suxiaomin.deepimagepai.enums.ResourceStatus;

/**
 * Image 服务接口
 */
public interface ImageService {

    /**
     * 生成预签名 URL
     */
    PresignResponse generatePresignedUrl(PresignRequest request);

    /**
     * 确认上传
     */
    void confirmUpload(String imageId);

    /**
     * 提交元数据
     */
    void submitMetadata(MetadataRequest request);

    /**
     * 获取图像详情
     */
    ImageDetailResponse getImageDetail(String imageId);

    /**
     * 获取图像列表（分页）
     */
    ImageListResponse listImages(int page, int size, ResourceStatus status);
}
