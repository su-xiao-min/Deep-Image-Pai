package com.suxiaomin.deepimagepai.service;

import java.util.Map;

/**
 * OCR 服务接口
 */
public interface OcrService {

    /**
     * 提交 OCR 任务
     *
     * @param imageId  图片 ID
     * @param imageUrl 图片 URL
     * @param metadata 元数据（包含 title, dynasty 等）
     */
    void submitOcrTask(String imageId, String imageUrl, Map<String, Object> metadata);

    /**
     * 处理 OCR 回调
     *
     * @param imageId 图片 ID
     * @param detail  OCR 识别结果
     */
    void handleOcrCallback(String imageId, String detail);
}
