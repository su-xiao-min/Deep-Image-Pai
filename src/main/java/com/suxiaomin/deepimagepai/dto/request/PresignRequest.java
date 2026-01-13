package com.suxiaomin.deepimagepai.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 获取预签名 URL 请求
 */
@Data
public class PresignRequest {

    /**
     * 文件名
     */
    @NotBlank(message = "文件名不能为空")
    private String filename;

    /**
     * 内容类型（image/jpeg, image/png）
     */
    @NotBlank(message = "内容类型不能为空")
    @JsonProperty("content_type")
    private String contentType;
}
