package com.suxiaomin.deepimagepai.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 图像列表响应（分页格式）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageListResponse {
    /**
     * 总数量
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
    private List<ImageDetailResponse> results;
}
