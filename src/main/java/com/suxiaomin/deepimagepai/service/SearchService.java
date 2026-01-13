package com.suxiaomin.deepimagepai.service;

import com.suxiaomin.deepimagepai.dto.request.SearchRequest;
import com.suxiaomin.deepimagepai.dto.response.SearchResultResponse;

import java.util.List;

/**
 * 检索服务接口
 */
public interface SearchService {

    /**
     * 字段检索（按作者、朝代、主题等精确筛选）
     *
     * @param author  作者（可选）
     * @param dynasty 朝代（可选）
     * @param themes  主题标签（可选）
     * @param page    页码
     * @param size    每页数量
     * @return 检索结果
     */
    SearchResultResponse fieldSearch(
            String author,
            String dynasty,
            List<String> themes,
            int page,
            int size
    );

    /**
     * 自然语言检索（向量相似度 + BM25）
     *
     * @param request 检索请求
     * @return 检索结果
     */
    SearchResultResponse naturalLanguageSearch(SearchRequest request);
}
