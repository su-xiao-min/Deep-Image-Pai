package com.suxiaomin.deepimagepai.entity;

import com.suxiaomin.deepimagepai.enums.ResourceStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 图像实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Image {
    /**
     * 图片唯一标识
     */
    private String imageId;

    /**
     * 图片标题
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
     * 主题标签，如["山水", "田园"]
     */
    private List<String> themes;

    /**
     * OSS 图片 URL
     */
    private String imageUrl;

    /**
     * 资源状态
     */
    private ResourceStatus resourceStatus;

    /**
     * OCR 原始结果
     */
    private String rawOcrDetail;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
