package com.suxiaomin.deepimagepai.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * OCR 回调请求包装类
 * 用于接收OCR服务的完整响应格式
 */
@Data
public class OcrCallbackWrapper {

    @JsonProperty("code")
    private Integer code;

    @JsonProperty("message")
    private String message;

    @JsonProperty("data")
    private OcrCallbackData data;

    /**
     * 内部数据类
     */
    @Data
    public static class OcrCallbackData {
        @JsonProperty("image_id")
        private String imageId;

        @JsonProperty("detail")
        private String detail;
    }
}
