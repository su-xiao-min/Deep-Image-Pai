package com.suxiaomin.deepimagepai.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预签名 URL 响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PresignResponse {
    /**
     * 图片 ID
     */
    @JsonProperty("image_id")
    private String imageId;

    /**
     * 上传 URL
     */
    @JsonProperty("upload_url")
    private String uploadUrl;

    /**
     * 过期时间（秒）
     */
    @JsonProperty("expires_in")
    private Integer expiresIn;
}
