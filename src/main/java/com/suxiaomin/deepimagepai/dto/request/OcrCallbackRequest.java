package com.suxiaomin.deepimagepai.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * OCR 回调请求
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OcrCallbackRequest {

    /**
     * 图片 ID
     */
    @NotBlank(message = "图片ID不能为空")
    @JsonProperty("image_id")
    private String imageId;

    /**
     * OCR 识别结果
     */
    @NotBlank(message = "OCR结果不能为空")
    private String detail;
}
