package com.suxiaomin.deepimagepai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Elasticsearch 搜索结果封装类
 */
@Data
@AllArgsConstructor
public class EsSearchResult {

    /**
     * 总命中数
     */
    private long total;

    /**
     * 结果列表
     */
    private List<Map<String, Object>> results;
}