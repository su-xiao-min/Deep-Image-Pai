package com.suxiaomin.deepimagepai.controller;

import com.suxiaomin.deepimagepai.dto.request.OcrCallbackWrapper;
import com.suxiaomin.deepimagepai.dto.response.ApiResponse;
import com.suxiaomin.deepimagepai.dto.response.OcrCallbackResponse;
import com.suxiaomin.deepimagepai.service.OcrService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * OCR 回调控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/ocr")
@RequiredArgsConstructor
public class OcrController {

    private final OcrService ocrService;

    /**
     * OCR 回调接口
     * POST /api/ocr/callback
     *
     * @param wrapper OCR回调请求（包装格式：{code, message, data: {image_id, detail}}）
     * @return 统一返回格式，包含确认信息
     */
    @PostMapping("/callback")
    public ApiResponse<OcrCallbackResponse> handleOcrCallback(@RequestBody OcrCallbackWrapper wrapper) {

        // 校验必要字段
        if (wrapper.getData() == null) {
            log.error("OCR回调缺少data字段");
            return ApiResponse.error("OCR回调缺少data字段");
        }

        String imageId = wrapper.getData().getImageId();
        String detail = wrapper.getData().getDetail();

        if (imageId == null || imageId.isEmpty()) {
            log.error("OCR回调缺少imageId");
            return ApiResponse.error("OCR回调缺少imageId");
        }

        if (detail == null || detail.isEmpty()) {
            log.error("OCR回调缺少detail");
            return ApiResponse.error("OCR回调缺少detail");
        }

        log.info("收到OCR回调请求: imageId={}, detail={}", imageId,
                 detail.substring(0, Math.min(50, detail.length())) + "...");

        try {
            // 处理回调
            ocrService.handleOcrCallback(imageId, detail);

            // 返回确认信息
            OcrCallbackResponse response = new OcrCallbackResponse(
                    imageId,
                    "OCR_DONE",
                    "Callback processed successfully"
            );

            log.info("OCR回调处理成功: imageId={}", imageId);
            return ApiResponse.success("OCR callback processed successfully", response);

        } catch (Exception e) {
            log.error("处理OCR回调失败: imageId={}, error={}", imageId, e.getMessage(), e);
            return ApiResponse.error("处理OCR回调失败: " + e.getMessage());
        }
    }
}
