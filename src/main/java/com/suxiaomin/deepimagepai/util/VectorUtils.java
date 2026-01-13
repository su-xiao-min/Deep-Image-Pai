package com.suxiaomin.deepimagepai.util;

import java.util.ArrayList;
import java.util.List;

/**
 * 向量工具类
 * 用于处理向量格式的转换
 */
public class VectorUtils {

    /**
     * 将 float[] 数组转换为 List<Double>
     * 用于 Elasticsearch 索引文档时向量字段的序列化
     *
     * @param vector float 数组
     * @return Double 列表
     */
    public static List<Double> toDoubleList(float[] vector) {
        if (vector == null) {
            return new ArrayList<>();
        }

        List<Double> list = new ArrayList<>(vector.length);
        for (float v : vector) {
            list.add((double) v);
        }
        return list;
    }

    /**
     * 将 float[] 数组转换为 List<Float>
     * 用于 Elasticsearch KNN 查询的 queryVector 参数
     *
     * @param vector float 数组
     * @return Float 列表
     */
    public static List<Float> toFloatList(float[] vector) {
        if (vector == null) {
            return new ArrayList<>();
        }

        List<Float> list = new ArrayList<>(vector.length);
        for (float v : vector) {
            list.add(v);
        }
        return list;
    }

    /**
     * 将 List<Double> 转换为 float[] 数组
     * 用于从 ES 文档反序列化向量
     *
     * @param list Double 列表
     * @return float 数组
     */
    public static float[] toFloatArray(List<Double> list) {
        if (list == null || list.isEmpty()) {
            return new float[0];
        }

        float[] array = new float[list.size()];
        for (int i = 0; i < list.size(); i++) {
            array[i] = list.get(i).floatValue();
        }
        return array;
    }

    /**
     * 验证向量维度是否匹配
     *
     * @param vector   向量数组
     * @param expected 期望的维度
     * @return 是否匹配
     */
    public static boolean validateDimension(float[] vector, int expected) {
        return vector != null && vector.length == expected;
    }

    /**
     * 计算两个向量的余弦相似度
     *
     * @param vec1 向量1
     * @param vec2 向量2
     * @return 余弦相似度（-1 到 1 之间）
     */
    public static double cosineSimilarity(float[] vec1, float[] vec2) {
        if (vec1 == null || vec2 == null || vec1.length != vec2.length) {
            throw new IllegalArgumentException("Vectors must be non-null and of the same length");
        }

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < vec1.length; i++) {
            dotProduct += vec1[i] * vec2[i];
            norm1 += vec1[i] * vec1[i];
            norm2 += vec2[i] * vec2[i];
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
