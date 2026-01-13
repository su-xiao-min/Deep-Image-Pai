package com.suxiaomin.deepimagepai.service;

import java.util.List;

/**
 * Embedding 服务接口
 */
public interface EmbeddingService {

    /**
     * 生成向量
     *
     * @param text 输入文本
     * @return 向量数组（1024维）
     */
    float[] generateEmbedding(String text);

    /**
     * 批量生成向量
     *
     * @param texts 输入文本列表
     * @return 向量列表
     */
    List<float[]> batchGenerateEmbeddings(List<String> texts);
}
