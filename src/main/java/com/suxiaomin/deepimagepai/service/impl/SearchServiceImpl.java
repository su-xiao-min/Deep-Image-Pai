package com.suxiaomin.deepimagepai.service.impl;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import com.suxiaomin.deepimagepai.dto.EsSearchResult;
import com.suxiaomin.deepimagepai.dto.request.SearchRequest;
import com.suxiaomin.deepimagepai.dto.response.SearchResultResponse;
import com.suxiaomin.deepimagepai.entity.Image;
import com.suxiaomin.deepimagepai.enums.ResourceStatus;
import com.suxiaomin.deepimagepai.mapper.ImageMapper;
import com.suxiaomin.deepimagepai.service.EmbeddingService;
import com.suxiaomin.deepimagepai.service.ElasticsearchService;
import com.suxiaomin.deepimagepai.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 检索服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private final ElasticsearchService elasticsearchService;
    private final EmbeddingService embeddingService;
    private final ImageMapper imageMapper;

    @Override
    public SearchResultResponse fieldSearch(
            String author,
            String dynasty,
            List<String> themes,
            int page,
            int size
    ) {
        log.info("字段检索：author={}, dynasty={}, themes={}, page={}, size={}",
                author, dynasty, themes, page, size);

        try {
            // 构建 BoolQuery（组合查询）
            List<Query> mustQueries = new ArrayList<>();

            // 作者精确匹配
            if (author != null && !author.isEmpty()) {
                mustQueries.add(Query.of(q -> q
                        .term(t -> t
                                .field("author")
                                .value(author)
                        )
                ));
            }

            // 朝代精确匹配
            if (dynasty != null && !dynasty.isEmpty()) {
                mustQueries.add(Query.of(q -> q
                        .term(t -> t
                                .field("dynasty")
                                .value(dynasty)
                        )
                ));
            }

            // 主题标签精确匹配（terms 查询）
            if (themes != null && !themes.isEmpty()) {
                mustQueries.add(Query.of(q -> q
                        .terms(t -> t
                                .field("themes")
                                .terms(ts -> ts
                                        .value(themes.stream()
                                                .map(v -> co.elastic.clients.elasticsearch._types.FieldValue.of(v))
                                                .toList())
                                )
                        )
                ));
            }

            // 组合所有查询条件
            Query finalQuery;
            if (mustQueries.isEmpty()) {
                // 拒绝无条件查询，防止返回海量数据
                throw new IllegalArgumentException(
                        "At least one search condition is required (author, dynasty, or themes)"
                );
            } else if (mustQueries.size() == 1) {
                // 如果只有一个条件，直接使用
                finalQuery = mustQueries.get(0);
            } else {
                // 多个条件使用 bool must 查询
                finalQuery = Query.of(q -> q
                        .bool(b -> b.must(mustQueries))
                );
            }

            // 计算分页参数
            int from = (page - 1) * size;

            // 执行检索（使用 ES 原生分页）
            EsSearchResult esSearchResult = elasticsearchService.searchWithPagination(
                    finalQuery,
                    from,
                    size
            );

            List<Map<String, Object>> esResults = esSearchResult.getResults();
            long totalHits = esSearchResult.getTotal();

            // 从 MySQL 获取完整的图片详情
            List<SearchResultResponse.ImageSearchItem> items = new ArrayList<>();
            for (Map<String, Object> esDoc : esResults) {
                String imageId = (String) esDoc.get("image_id");
                Image image = imageMapper.selectById(imageId);

                // 只返回 AVAILABLE 状态的图片
                if (image != null && image.getResourceStatus() == ResourceStatus.AVAILABLE) {
                    items.add(toSearchItem(image, esDoc));
                }
            }

            log.info("字段检索完成：total_hits={}, filtered_items={}, returned={}", totalHits, items.size(), items.size());
            return new SearchResultResponse(totalHits, page, size, items);

        } catch (IOException e) {
            log.error("字段检索失败", e);
            return new SearchResultResponse(0L, page, size, new ArrayList<>());
        }
    }

    @Override
    public SearchResultResponse naturalLanguageSearch(SearchRequest request) {
        log.info("自然语言检索：query={}, page={}, size={}",
                request.getQuery(), request.getPage(), request.getSize());

        try {
            // 1. 生成查询文本的 embedding
            float[] queryEmbedding = embeddingService.generateEmbedding(request.getQuery());
            log.info("查询文本 embedding 维度：{}", queryEmbedding.length);

            // 2. 向量检索限制：不支持深度分页
            // 向量检索的性能与返回数量成正比，所以限制最大返回数量
            int maxSize = 100;  // 向量检索最大返回数量

            // 只支持第一页，或者限制总返回数量不超过 maxSize
            if (request.getPage() > 1 && (request.getPage() - 1) * request.getSize() >= maxSize) {
                log.warn("向量检索不支持深度分页，page={} 超出范围，最大支持 {} 条结果",
                        request.getPage(), maxSize);

                // 返回空结果，但提示用户限制
                SearchResultResponse response = new SearchResultResponse(
                        (long) maxSize,
                        request.getPage(),
                        request.getSize(),
                        new ArrayList<>()
                );

                // 设置提示信息（通过扩展响应或在 message 中说明）
                log.info("提示：自然语言检索仅展示前 {} 条最相关的结果", maxSize);

                return response;
            }

            // 计算实际需要从 ES 获取的数量
            int fetchSize = Math.min(request.getPage() * request.getSize(), maxSize);

            // 3. 执行向量检索
            EsSearchResult esSearchResult = elasticsearchService.vectorSearch(
                    queryEmbedding,
                    fetchSize
            );

            List<Map<String, Object>> esResults = esSearchResult.getResults();
            long totalHits = esSearchResult.getTotal();

            // 4. 从 MySQL 获取完整的图片详情
            List<SearchResultResponse.ImageSearchItem> items = new ArrayList<>();
            for (Map<String, Object> esDoc : esResults) {
                String imageId = (String) esDoc.get("image_id");
                Image image = imageMapper.selectById(imageId);

                // 只返回 AVAILABLE 状态的图片
                if (image != null && image.getResourceStatus() == ResourceStatus.AVAILABLE) {
                    items.add(toSearchItem(image, esDoc));
                }
            }

            // 5. 分页处理（内存分页）
            int total = items.size();
            int start = (request.getPage() - 1) * request.getSize();
            int end = Math.min(start + request.getSize(), total);

            List<SearchResultResponse.ImageSearchItem> pagedItems =
                    start < total ? items.subList(start, end) : new ArrayList<>();

            log.info("自然语言检索完成：total_hits={}, filtered_items={}, fetched={}, max_size={}",
                    totalHits, total, esResults.size(), maxSize);

            // 添加日志提示
            if (total >= maxSize) {
                log.info("提示：已达到最大结果数量限制（{}条），仅展示最相关的结果", maxSize);
            }

            return new SearchResultResponse(
                    Math.min(totalHits, maxSize),  // 限制最大显示数量
                    request.getPage(),
                    request.getSize(),
                    pagedItems
            );

        } catch (Exception e) {
            log.error("自然语言检索失败：query={}", request.getQuery(), e);
            return new SearchResultResponse(0L, request.getPage(), request.getSize(), new ArrayList<>());
        }
    }

    /**
     * 将 ES 文档和 MySQL 数据转换为检索结果项
     */
    private SearchResultResponse.ImageSearchItem toSearchItem(
            Image image,
            Map<String, Object> esDoc
    ) {
        // 从 ES 文档中提取得分
        Double scoreDouble = (Double) esDoc.get("_score");
        Float score = scoreDouble != null ? scoreDouble.floatValue() : null;

        return new SearchResultResponse.ImageSearchItem(
                image.getImageId(),
                image.getTitle(),
                image.getDynasty(),
                image.getAuthor(),
                image.getThemes(),
                image.getImageUrl(),
                image.getRawOcrDetail(),
                score
        );
    }
}
