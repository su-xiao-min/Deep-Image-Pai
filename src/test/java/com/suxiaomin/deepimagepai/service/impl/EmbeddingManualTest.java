package com.suxiaomin.deepimagepai.service.impl;

import com.suxiaomin.deepimagepai.service.EmbeddingService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Embedding 服务手动测试类
 *
 * 使用方法：
 * 1. 确保 Embedding API Key 已配置（application.yml）
 * 2. 运行测试方法
 * 3. 查看控制台输出
 *
 * 注意：
 * - 这是手动测试，不会在 CI/CD 中运行
 * - 测试会发送真实的 HTTP 请求到阿里云 DashScope
 * - 需要网络连接
 */
@Disabled("手动测试，默认禁用")
@SpringBootTest
public class EmbeddingManualTest {

    @Autowired
    private EmbeddingService embeddingService;

    /**
     * 测试单个文本的 Embedding 生成
     */
    @Test
    public void testGenerateEmbedding() {
        // ========== 准备测试数据 ==========

        String text = "这是一幅描绘秋天山林的山水画，画面中秋叶纷飞，群山缭绕，远处云雾弥漫，山间溪流潺潺，意境幽远。";

        System.out.println("==========================================");
        System.out.println("Embedding 服务测试");
        System.out.println("==========================================");
        System.out.println("测试文本: " + text);
        System.out.println("文本长度: " + text.length() + " 字符");
        System.out.println("==========================================");
        System.out.println();

        // ========== 生成 Embedding ==========

        try {
            long startTime = System.currentTimeMillis();

            float[] embedding = embeddingService.generateEmbedding(text);

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            // ========== 打印结果 ==========

            System.out.println("========== Embedding 生成成功 ✅ ==========");
            System.out.println("生成时间: " + duration + " ms");
            System.out.println("向量维度: " + embedding.length);
            System.out.println();
            System.out.println("========== 前 10 个向量值 ==========");
            for (int i = 0; i < Math.min(10, embedding.length); i++) {
                System.out.printf("embedding[%d] = %.15f%n", i, embedding[i]);
            }
            System.out.println("====================================");
            System.out.println();

            // ========== 验证维度 ==========

            if (embedding.length == 1024) {
                System.out.println("✅ 向量维度验证通过 (1024)");
            } else {
                System.out.println("❌ 向量维度错误，预期 1024，实际 " + embedding.length);
            }

            // ========== 验证向量范围 ==========

            double min = Double.MAX_VALUE;
            double max = Double.MIN_VALUE;
            for (float v : embedding) {
                if (v < min) min = v;
                if (v > max) max = v;
            }

            System.out.println("✅ 向量值范围: [" + min + ", " + max + "]");
            System.out.println("====================================");

        } catch (Exception e) {
            // ========== 打印错误 ==========

            System.out.println("========== Embedding 生成失败 ❌ ==========");
            System.out.println("错误类型: " + e.getClass().getSimpleName());
            System.out.println("错误消息: " + e.getMessage());
            e.printStackTrace();
            System.out.println("====================================");
        }
    }

    /**
     * 测试批量 Embedding 生成
     */
    @Test
    public void testBatchGenerateEmbeddings() {
        // ========== 准备测试数据 ==========

        java.util.List<String> texts = java.util.List.of(
                "秋山图，宋代山水画精品。",
                "画面描绘群山缭绕，秋叶纷飞。",
                "远处云雾弥漫，山间溪流潺潺。",
                "这是一幅描绘秋天山林的山水画。",
                "意境幽远，笔法细腻。"
        );

        System.out.println("==========================================");
        System.out.println("批量 Embedding 生成测试");
        System.out.println("==========================================");
        System.out.println("文本数量: " + texts.size());
        for (int i = 0; i < texts.size(); i++) {
            System.out.println("  文本 " + (i + 1) + ": " + texts.get(i));
        }
        System.out.println("==========================================");
        System.out.println();

        // ========== 批量生成 Embedding ==========

        try {
            long startTime = System.currentTimeMillis();

            java.util.List<float[]> embeddings = embeddingService.batchGenerateEmbeddings(texts);

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            // ========== 打印结果 ==========

            System.out.println("========== 批量 Embedding 生成成功 ✅ ==========");
            System.out.println("生成时间: " + duration + " ms");
            System.out.println("向量数量: " + embeddings.size());
            System.out.println("平均每个向量: " + (duration / embeddings.size()) + " ms");
            System.out.println();

            for (int i = 0; i < embeddings.size(); i++) {
                float[] embedding = embeddings.get(i);
                System.out.println("---------- 向量 " + (i + 1) + " ----------");
                System.out.println("维度: " + embedding.length);
                System.out.println("前 5 个值: ");
                for (int j = 0; j < Math.min(5, embedding.length); j++) {
                    System.out.printf("  %.15f", embedding[j]);
                }
                System.out.println();
            }
            System.out.println("====================================");

            // ========== 验证数量 ==========

            if (embeddings.size() == texts.size()) {
                System.out.println("✅ 向量数量验证通过");
            } else {
                System.out.println("❌ 向量数量错误，预期 " + texts.size() + "，实际 " + embeddings.size());
            }

            // ========== 验证所有向量维度 ==========

            boolean allValid = true;
            for (float[] embedding : embeddings) {
                if (embedding.length != 1024) {
                    allValid = false;
                    break;
                }
            }

            if (allValid) {
                System.out.println("✅ 所有向量维度验证通过 (1024)");
            } else {
                System.out.println("❌ 部分向量维度错误");
            }

            System.out.println("====================================");

        } catch (Exception e) {
            // ========== 打印错误 ==========

            System.out.println("========== 批量 Embedding 生成失败 ❌ ==========");
            System.out.println("错误类型: " + e.getClass().getSimpleName());
            System.out.println("错误消息: " + e.getMessage());
            e.printStackTrace();
            System.out.println("====================================");
        }
    }

    /**
     * 测试不同类型的文本
     */
    @Test
    public void testDifferentTypesOfText() {
        // ========== 准备测试数据 ==========

        java.util.List<String> testCases = java.util.List.of(
                "短文本",
                "这是一段中等长度的文本，用于测试 Embedding 生成效果。",
                "这是一段较长的文本。画面描绘群山缭绕，秋叶纷飞，远处云雾弥漫，山间溪流潺潺，意境幽远。笔法细腻，色彩丰富，构图严谨，是一幅难得的山水画精品。",
                "包含特殊字符的文本：你好，世界！©2025™®℠https://example.com",
                "包含数字的文本：2025年1月11日，价格¥1234.56，数量100个"
        );

        System.out.println("==========================================");
        System.out.println("不同类型文本的 Embedding 生成测试");
        System.out.println("==========================================");
        System.out.println("测试用例数量: " + testCases.size());
        System.out.println("==========================================");
        System.out.println();

        for (int i = 0; i < testCases.size(); i++) {
            String text = testCases.get(i);

            System.out.println("========== 测试用例 " + (i + 1) + " ==========");
            System.out.println("文本: " + text);
            System.out.println("长度: " + text.length() + " 字符");

            try {
                long startTime = System.currentTimeMillis();
                float[] embedding = embeddingService.generateEmbedding(text);
                long duration = System.currentTimeMillis() - startTime;

                System.out.println("✅ 生成成功");
                System.out.println("   时间: " + duration + " ms");
                System.out.println("   维度: " + embedding.length);

                // 验证维度
                if (embedding.length == 1024) {
                    System.out.println("   ✅ 维度正确");
                } else {
                    System.out.println("   ❌ 维度错误，预期 1024");
                }

            } catch (Exception e) {
                System.out.println("❌ 生成失败: " + e.getMessage());
            }

            System.out.println("====================================");
            System.out.println();
        }
    }

    /**
     * 性能测试
     */
    @Test
    public void testPerformance() {
        // ========== 准备测试数据 ==========

        String text = "这是一幅描绘秋天山林的山水画，画面中秋叶纷飞，群山缭绕，远处云雾弥漫，山间溪流潺潺，意境幽远。";

        int iterationCount = 10;

        System.out.println("==========================================");
        System.out.println("Embedding 性能测试");
        System.out.println("==========================================");
        System.out.println("迭代次数: " + iterationCount);
        System.out.println("测试文本: " + text);
        System.out.println("==========================================");
        System.out.println();

        java.util.List<Long> durations = new java.util.ArrayList<>();

        // ========== 执行多次测试 ==========

        for (int i = 0; i < iterationCount; i++) {
            try {
                long startTime = System.currentTimeMillis();
                float[] embedding = embeddingService.generateEmbedding(text);
                long duration = System.currentTimeMillis() - startTime;

                durations.add(duration);

                System.out.println("第 " + (i + 1) + " 次: " + duration + " ms, 维度: " + embedding.length);

            } catch (Exception e) {
                System.out.println("第 " + (i + 1) + " 次: 失败 - " + e.getMessage());
            }
        }

        // ========== 统计结果 ==========

        if (!durations.isEmpty()) {
            long min = java.util.Collections.min(durations);
            long max = java.util.Collections.max(durations);
            double avg = durations.stream().mapToLong(Long::longValue).average().orElse(0);

            System.out.println();
            System.out.println("========== 性能统计 ==========");
            System.out.println("最小时间: " + min + " ms");
            System.out.println("最大时间: " + max + " ms");
            System.out.println("平均时间: " + String.format("%.2f", avg) + " ms");
            System.out.println("====================================");
        }
    }
}
