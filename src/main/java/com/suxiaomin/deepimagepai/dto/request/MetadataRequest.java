package com.suxiaomin.deepimagepai.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * 提交元数据请求
 */
@Data
public class MetadataRequest {

    /**
     * 图片 ID
     */
    @NotBlank(message = "图片ID不能为空")
    @JsonProperty("image_id")
    private String imageId;

    /**
     * OSS 图片 URL
     */
    @NotBlank(message = "图片URL不能为空")
    private String url;

    /**
     * 图片标题
     */
    @NotBlank(message = "标题不能为空")
    @Size(min = 1, max = 255, message = "标题长度必须在1-255之间")
    private String title;

    /**
     * 朝代
     */
    private String dynasty;

    /**
     * 主题标签
     */
    private List<String> themes;

    /**
     * 作者
     */
    private String author;
}
