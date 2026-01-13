package com.suxiaomin.deepimagepai.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * OCR 服务手动测试类
 *
 * 使用方法：
 * 1. 确保 OCR 服务正在运行（http://i-1.gpushare.com:8212/image/detail）
 * 2. 运行测试方法
 * 3. 查看控制台输出
 *
 * 注意：
 * - 这是手动测试，不会在 CI/CD 中运行
 * - 测试会发送真实的 HTTP 请求
 * - 需要网络连接
 */
@Disabled("手动测试，默认禁用")
public class OcrManualTest {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * OCR 服务地址
     */
    private static final String OCR_SERVICE_URL = "http://i-1.gpushare.com:8212/image/detail";

    /**
     * 测试图片 URL（用户提供的图片）
     */
    private static final String TEST_IMAGE_URL = "https://suxiaomin-tuil.oss-cn-wuhan-lr.aliyuncs.com/UseImage/girl_windows.jpg";

    /**
     * 回调地址（如果需要测试回调，需要使用 ngrok 等工具暴露本地服务）
     */
    private static final String CALLBACK_URL = "https://scissile-carmelia-disjointedly.ngrok-free.dev/api/ocr/callback";

    @Test
    public void testOcrService() throws Exception {
        // ========== 准备测试数据 ==========

        String imageId = "test_img_" + System.currentTimeMillis();
        String imageUrl = TEST_IMAGE_URL;

        // 构建元数据
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("title", "测试图片");
        metadata.put("dynasty", "现代");
        metadata.put("author", "测试作者");

        // 构建 OCR 请求
        Map<String, Object> request = new HashMap<>();
        request.put("image_id", imageId);
        request.put("image_url", imageUrl);
        request.put("metadata", metadata);
        request.put("callback_url", CALLBACK_URL);

        System.out.println("========== OCR 服务测试 ==========");
        System.out.println("请求 URL: " + OCR_SERVICE_URL);
        System.out.println("请求 Body:");
        System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(request));
        System.out.println("====================================");
        System.out.println();

        // ========== 发送请求 ==========

        try {
            long startTime = System.currentTimeMillis();

            // 发送 POST 请求
            String response = restTemplate.postForObject(OCR_SERVICE_URL, request, String.class);

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            // ========== 打印结果 ==========

            System.out.println("========== OCR 服务响应 ==========");
            System.out.println("响应状态: 成功");
            System.out.println("响应时间: " + duration + " ms");
            System.out.println("响应内容:");
            System.out.println(response);
            System.out.println("====================================");
            System.out.println();

            // 解析响应（如果返回的是 JSON）
            try {
                Map<String, Object> responseMap = objectMapper.readValue(response, Map.class);
                System.out.println("========== 解析后的响应 ==========");
                System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(responseMap));
                System.out.println("====================================");
            } catch (Exception e) {
                System.out.println("响应不是有效的 JSON 格式");
            }

        } catch (Exception e) {
            // ========== 打印错误 ==========

            System.out.println("========== OCR 请求失败 ==========");
            System.out.println("错误类型: " + e.getClass().getSimpleName());
            System.out.println("错误消息: " + e.getMessage());
            e.printStackTrace();
            System.out.println("====================================");
        }
    }

    @Test
    public void testOcrServiceWithoutCallback() throws Exception {
        // ========== 准备测试数据 ==========

        String imageId = "test_img_no_callback_" + System.currentTimeMillis();
        String imageUrl = TEST_IMAGE_URL;

        // 构建元数据
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("title", "测试图片（无回调）");
        metadata.put("dynasty", "现代");
        metadata.put("author", "测试作者");

        // 构建 OCR 请求（不包含回调 URL）
        Map<String, Object> request = new HashMap<>();
        request.put("image_id", imageId);
        request.put("image_url", imageUrl);
        request.put("metadata", metadata);

        System.out.println("========== OCR 服务测试（无回调） ==========");
        System.out.println("请求 URL: " + OCR_SERVICE_URL);
        System.out.println("请求 Body:");
        System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(request));
        System.out.println("====================================");
        System.out.println();

        // ========== 发送请求 ==========

        try {
            long startTime = System.currentTimeMillis();

            // 发送 POST 请求
            String response = restTemplate.postForObject(OCR_SERVICE_URL, request, String.class);

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            // ========== 打印结果 ==========

            System.out.println("========== OCR 服务响应 ==========");
            System.out.println("响应状态: 成功");
            System.out.println("响应时间: " + duration + " ms");
            System.out.println("响应内容:");
            System.out.println(response);
            System.out.println("====================================");
            System.out.println();

            // 解析响应（如果返回的是 JSON）
            try {
                Map<String, Object> responseMap = objectMapper.readValue(response, Map.class);
                System.out.println("========== 解析后的响应 ==========");
                System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(responseMap));
                System.out.println("====================================");
            } catch (Exception e) {
                System.out.println("响应不是有效的 JSON 格式");
            }

        } catch (Exception e) {
            // ========== 打印错误 ==========

            System.out.println("========== OCR 请求失败 ==========");
            System.out.println("错误类型: " + e.getClass().getSimpleName());
            System.out.println("错误消息: " + e.getMessage());
            e.printStackTrace();
            System.out.println("====================================");
        }
    }

    /**
     * 测试不同的图片
     */
    @Test
    public void testOcrServiceWithCustomImage() throws Exception {
        // 你可以修改这里的图片 URL
        String customImageUrl = TEST_IMAGE_URL; // 默认使用用户提供的图片
        // String customImageUrl = "https://your-custom-image-url.jpg";

        // ========== 准备测试数据 ==========

        String imageId = "test_img_custom_" + System.currentTimeMillis();

        // 构建元数据
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("title", "自定义测试图片");
        metadata.put("dynasty", "现代");
        metadata.put("author", "测试作者");

        // 构建 OCR 请求
        Map<String, Object> request = new HashMap<>();
        request.put("image_id", imageId);
        request.put("image_url", customImageUrl);
        request.put("metadata", metadata);

        System.out.println("========== OCR 服务测试（自定义图片） ==========");
        System.out.println("图片 URL: " + customImageUrl);
        System.out.println("请求 URL: " + OCR_SERVICE_URL);
        System.out.println("请求 Body:");
        System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(request));
        System.out.println("====================================");
        System.out.println();

        // ========== 发送请求 ==========

        try {
            long startTime = System.currentTimeMillis();

            // 发送 POST 请求
            String response = restTemplate.postForObject(OCR_SERVICE_URL, request, String.class);

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            // ========== 打印结果 ==========

            System.out.println("========== OCR 服务响应 ==========");
            System.out.println("响应状态: 成功");
            System.out.println("响应时间: " + duration + " ms");
            System.out.println("响应内容:");
            System.out.println(response);
            System.out.println("====================================");
            System.out.println();

            // 解析响应（如果返回的是 JSON）
            try {
                Map<String, Object> responseMap = objectMapper.readValue(response, Map.class);
                System.out.println("========== 解析后的响应 ==========");
                System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(responseMap));
                System.out.println("====================================");
            } catch (Exception e) {
                System.out.println("响应不是有效的 JSON 格式");
            }

        } catch (Exception e) {
            // ========== 打印错误 ==========

            System.out.println("========== OCR 请求失败 ==========");
            System.out.println("错误类型: " + e.getClass().getSimpleName());
            System.out.println("错误消息: " + e.getMessage());
            e.printStackTrace();
            System.out.println("====================================");
        }
    }
}
