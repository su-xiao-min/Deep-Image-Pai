package com.suxiaomin.deepimagepai.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 上传确认请求
 */
@Data
public class UploadConfirmRequest {

    /**
     * 图片 ID
     */
    @NotBlank(message = "图片ID不能为空")
    @JsonProperty("image_id")
    private String imageId;
}
