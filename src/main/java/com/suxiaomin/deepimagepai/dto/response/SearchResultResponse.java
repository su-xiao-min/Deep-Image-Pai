package com.suxiaomin.deepimagepai.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 检索结果响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchResultResponse {
    /**
     * 总数
     */
    private Long total;

    /**
     * 当前页码
     */
    private Integer page;

    /**
     * 每页数量
     */
    private Integer size;

    /**
     * 结果列表
     */
    private List<ImageSearchItem> results;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImageSearchItem {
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
         * OCR 识别结果
         */
        @JsonProperty("raw_ocr_detail")
        private String rawOcrDetail;

        /**
         * 相关度分数
         */
        private Float score;
    }
}
