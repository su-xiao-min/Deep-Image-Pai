package com.suxiaomin.deepimagepai.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * OCR 回调响应
 */
public record OcrCallbackResponse(
        @JsonProperty("image_id") String imageId,
        String status,
        String message
) {
}
