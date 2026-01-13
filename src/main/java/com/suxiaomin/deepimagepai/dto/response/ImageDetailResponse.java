package com.suxiaomin.deepimagepai.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.suxiaomin.deepimagepai.enums.ResourceStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 图像详情响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageDetailResponse {
    /**
     * 图片 ID
     */
    @JsonProperty("image_id")
    private String imageId;

    /**
     * 标题
     */
    private String title;

    /**
     * 朝代
     */
    private String dynasty;

    /**
     * 作者
     */
    private String author;

    /**
     * 主题标签
     */
    private List<String> themes;

    /**
     * 图片 URL
     */
    @JsonProperty("image_url")
    private String imageUrl;

    /**
     * 资源状态
     */
    @JsonProperty("resource_status")
    private ResourceStatus resourceStatus;

    /**
     * OCR 识别结果
     */
    @JsonProperty("raw_ocr_detail")
    private String rawOcrDetail;

    /**
     * 创建时间
     */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}
