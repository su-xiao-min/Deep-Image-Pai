package com.suxiaomin.deepimagepai.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.suxiaomin.deepimagepai.config.ElasticsearchConfig;
import com.suxiaomin.deepimagepai.dto.EsSearchResult;
import com.suxiaomin.deepimagepai.util.VectorUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Elasticsearch 服务类
 * 负责索引管理和文档操作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ElasticsearchService {

    private final ElasticsearchClient elasticsearchClient;
    private final ObjectMapper objectMapper;
    private final ElasticsearchConfig elasticsearchConfig;

    private static final String IMAGE_INDEX = "image_index";

    /**
     * 应用启动后自动初始化索引
     */
    @PostConstruct
    public void initializeIndex() {
        try {
            // 检查索引是否存在
            boolean exists = indexExists();

            if (!exists) {
                log.info("索引 {} 不存在，开始创建...", IMAGE_INDEX);
                createIndex();
                log.info("索引 {} 创建成功", IMAGE_INDEX);
            } else {
                log.info("索引 {} 已存在，跳过创建", IMAGE_INDEX);
            }
        } catch (Exception e) {
            log.error("初始化索引失败", e);
            // 不抛出异常，允许应用启动
        }
    }

    /**
     * 检查索引是否存在
     */
    public boolean indexExists() throws IOException {
        return elasticsearchClient.indices()
                .exists(e -> e.index(IMAGE_INDEX))
                .value();
    }

    /**
     * 创建索引
     */
    public void createIndex() throws IOException {
        // 读取索引映射文件
        ClassPathResource resource = new ClassPathResource("elasticsearch/image_index.json");
        InputStream inputStream = resource.getInputStream();
        String settings = new String(inputStream.readAllBytes());

        // 创建索引
        elasticsearchClient.indices()
                .create(c -> c.index(IMAGE_INDEX)
                        .withJson(new java.io.StringReader(settings)));

        log.info("索引 {} 创建成功", IMAGE_INDEX);
    }

    /**
     * 删除索引（谨慎使用）
     */
    public void deleteIndex() throws IOException {
        elasticsearchClient.indices()
                .delete(d -> d.index(IMAGE_INDEX));
        log.warn("索引 {} 已删除", IMAGE_INDEX);
    }

    /**
     * 索引文档（新增或更新）
     */
    public void indexDocument(String imageId, Map<String, Object> document) throws IOException {
        elasticsearchClient.index(i -> i
                .index(IMAGE_INDEX)
                .id(imageId)
                .document(document)
        );

        log.info("文档已索引：imageId={}", imageId);
    }

    /**
     * 批量索引文档
     */
    public void bulkIndexDocuments(List<Map<String, Object>> documents) throws IOException {
        var bulkRequest = new co.elastic.clients.elasticsearch.core.BulkRequest.Builder();

        for (Map<String, Object> doc : documents) {
            String imageId = (String) doc.get("image_id");
            bulkRequest.operations(op -> op
                    .index(idx -> idx
                            .index(IMAGE_INDEX)
                            .id(imageId)
                            .document(doc)
                    )
            );
        }

        elasticsearchClient.bulk(bulkRequest.build());
        log.info("批量索引完成，数量：{}", documents.size());
    }

    /**
     * 根据 image_id 删除文档
     */
    public void deleteDocument(String imageId) throws IOException {
        elasticsearchClient.delete(d -> d
                .index(IMAGE_INDEX)
                .id(imageId)
        );

        log.info("文档已删除：imageId={}", imageId);
    }

    /**
     * 根据查询条件检索文档
     */
    public List<Map<String, Object>> search(Query query) throws IOException {
        SearchResponse<Map> response = elasticsearchClient.search(s -> s
                        .index(IMAGE_INDEX)
                        .query(query),
                Map.class
        );

        List<Map<String, Object>> results = new ArrayList<>();
        for (Hit<Map> hit : response.hits().hits()) {
            results.add(hit.source());
        }

        log.info("检索完成，结果数量：{}", results.size());
        return results;
    }

    /**
     * 根据查询条件检索文档（带分页）
     *
     * @param query 查询条件
     * @param from  起始位置（从0开始）
     * @param size  返回结果数量
     * @return 包含总命中数和结果列表的检索结果
     */
    public EsSearchResult searchWithPagination(Query query, int from, int size) throws IOException {
        SearchResponse<Map> response = elasticsearchClient.search(s -> s
                        .index(IMAGE_INDEX)
                        .query(query)
                        .from(from)
                        .size(size),
                Map.class
        );

        List<Map<String, Object>> results = new ArrayList<>();
        for (Hit<Map> hit : response.hits().hits()) {
            results.add(hit.source());
        }

        // 获取总命中数
        long total = response.hits().total().value();

        log.info("分页检索完成：from={}, size={}, 总命中数：{}, 返回结果数量：{}", from, size, total, results.size());
        return new EsSearchResult(total, results);
    }

    /**
     * 向量相似度检索
     * 使用 KNN 查询（knn 作为顶层参数）
     *
     * @param embedding 向量
     * @param size      返回结果数量
     * @return 包含总命中数和结果列表的检索结果
     */
    public EsSearchResult vectorSearch(float[] embedding, int size) throws IOException {
        // 将 embedding 数组转换为 List<Float>（ES KNN 查询需要 Float 类型）
        List<Float> embeddingList = VectorUtils.toFloatList(embedding);

        int numCandidates = elasticsearchConfig.getKnn().getNumCandidates();

        // KNN 查询：knn 应该作为顶层参数，而不是嵌套在 query 中
        SearchResponse<Map> response = elasticsearchClient.search(s -> s
                        .index(IMAGE_INDEX)
                        .size(size)
                        .knn(k -> k
                                .field("embedding")
                                .queryVector(embeddingList)
                                .k(size)
                                .numCandidates(numCandidates)
                        ),
                Map.class
        );

        List<Map<String, Object>> results = new ArrayList<>();
        for (Hit<Map> hit : response.hits().hits()) {
            Map<String, Object> source = hit.source();
            // 添加得分信息
            source.put("_score", hit.score());
            results.add(source);
        }

        // 获取总命中数
        long total = response.hits().total().value();

        log.info("向量检索完成：总命中数：{}, 返回结果数量：{}", total, results.size());
        return new EsSearchResult(total, results);
    }

    /**
     * 混合检索（BM25 + 向量相似度）
     * 同时使用 knn 和 query 参数实现真正的混合检索
     *
     * @param textQuery 文本查询（BM25）
     * @param embedding 向量
     * @param size      返回结果数量
     * @return 包含总命中数和结果列表的检索结果
     */
    public EsSearchResult hybridSearch(
            Query textQuery,
            float[] embedding,
            int size
    ) throws IOException {
        // 将 embedding 数组转换为 List<Float>（ES KNN 查询需要 Float 类型）
        List<Float> embeddingList = VectorUtils.toFloatList(embedding);

        int numCandidates = elasticsearchConfig.getKnn().getNumCandidates();
        int hybridK = elasticsearchConfig.getKnn().getHybridK();

        // 混合检索：同时提供 knn 和 query 参数
        // ES 会自动结合两者的得分进行排序
        SearchResponse<Map> response = elasticsearchClient.search(s -> s
                        .index(IMAGE_INDEX)
                        .size(size)
                        .knn(k -> k
                                .field("embedding")
                                .queryVector(embeddingList)
                                .k(hybridK)
                                .numCandidates(numCandidates)
                        )
                        .query(textQuery),  // 同时包含文本查询
                Map.class
        );

        List<Map<String, Object>> results = new ArrayList<>();
        for (Hit<Map> hit : response.hits().hits()) {
            Map<String, Object> source = hit.source();
            source.put("_score", hit.score());
            results.add(source);
        }

        // 获取总命中数
        long total = response.hits().total().value();

        log.info("混合检索完成：总命中数：{}, 返回结果数量：{}", total, results.size());
        return new EsSearchResult(total, results);
    }
}
