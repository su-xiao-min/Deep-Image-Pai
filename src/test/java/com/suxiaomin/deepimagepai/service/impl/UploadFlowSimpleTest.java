package com.suxiaomin.deepimagepai.service.impl;

import com.suxiaomin.deepimagepai.dto.request.MetadataRequest;
import com.suxiaomin.deepimagepai.dto.request.PresignRequest;
import com.suxiaomin.deepimagepai.dto.response.ImageDetailResponse;
import com.suxiaomin.deepimagepai.dto.response.ImageListResponse;
import com.suxiaomin.deepimagepai.dto.response.PresignResponse;
import com.suxiaomin.deepimagepai.enums.ResourceStatus;
import com.suxiaomin.deepimagepai.service.ImageService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 上传流程简单集成测试
 *
 * 测试完整的前端上传流程
 * 注解@Disabled表示默认不运行，需要手动运行
 *
 * 运行方法：
 * 1. IDE：右键运行此类
 * 2. Maven: mvn test -Dtest=UploadFlowSimpleTest
 */
@Slf4j
@SpringBootTest
@DisplayName("上传流程集成测试")
public class UploadFlowSimpleTest {

    @Autowired
    private ImageService imageService;

    /**
     * 完整流程测试
     */
    @Test
    @Disabled("手动运行此测试") // 默认禁用，需要手动启用
    @DisplayName("测试完整上传流程")
    void testCompleteUploadFlow() {
        log.info("========================================");
        log.info("开始完整上传流程测试");
        log.info("========================================");

        // 步骤 1：生成预签名 URL
        log.info("步骤 1：生成预签名 URL");
        PresignRequest presignRequest = new PresignRequest();
        presignRequest.setFilename("test-image.jpg");
        presignRequest.setContentType("image/jpeg");

        PresignResponse presignResponse = imageService.generatePresignedUrl(presignRequest);
        assertNotNull(presignResponse, "预签名响应不应为空");
        assertNotNull(presignResponse.getImageId(), "Image ID不应为空");
        assertNotNull(presignResponse.getUploadUrl(), "Upload URL不应为空");

        String imageId = presignResponse.getImageId();
        log.info("✅ Image ID: {}", imageId);
        log.info("✅ Upload URL: {}", presignResponse.getUploadUrl());

        // 步骤 2：确认上传
        log.info("\n步骤 2：确认上传");
        imageService.confirmUpload(imageId);

        ImageDetailResponse imageAfterConfirm = imageService.getImageDetail(imageId);
        assertEquals(ResourceStatus.UPLOADED_NO_METADATA, imageAfterConfirm.getResourceStatus(),
                "状态应该是 UPLOADED_NO_METADATA");
        log.info("✅ 状态更新为: {}", imageAfterConfirm.getResourceStatus());

        // 步骤 3：提交元数据
        log.info("\n步骤 3：提交元数据");
        MetadataRequest metadataRequest = new MetadataRequest();
        metadataRequest.setImageId(imageId);
        metadataRequest.setUrl(presignResponse.getUploadUrl());
        metadataRequest.setTitle("自动化测试图片");
        metadataRequest.setDynasty("宋");
        metadataRequest.setAuthor("测试作者");
        metadataRequest.setThemes(List.of("山水", "测试"));

        imageService.submitMetadata(metadataRequest);
        log.info("✅ 元数据提交成功");

        // 步骤 4：获取图像详情
        log.info("\n步骤 4：获取图像详情");
        ImageDetailResponse detail = imageService.getImageDetail(imageId);
        assertNotNull(detail, "图像详情不应为空");
        assertEquals("自动化测试图片", detail.getTitle(), "标题应该匹配");
        assertEquals("宋", detail.getDynasty(), "朝代应该匹配");

        log.info("✅ Image ID: {}", detail.getImageId());
        log.info("✅ Title: {}", detail.getTitle());
        log.info("✅ Dynasty: {}", detail.getDynasty());
        log.info("✅ Author: {}", detail.getAuthor());
        log.info("✅ Themes: {}", detail.getThemes());
        log.info("✅ Status: {}", detail.getResourceStatus());

        // 步骤 5：获取图像列表
        log.info("\n步骤 5：获取图像列表");
        ImageListResponse listResponse = imageService.listImages(1, 10, null);
        assertNotNull(listResponse, "列表响应不应为空");
        assertNotNull(listResponse.getResults(), "结果列表不应为空");

        log.info("✅ Total: {}", listResponse.getTotal());
        log.info("✅ Page: {}", listResponse.getPage());
        log.info("✅ Size: {}", listResponse.getSize());
        log.info("✅ Results Count: {}", listResponse.getResults().size());

        // 查找我们刚才创建的图片
        boolean found = listResponse.getResults().stream()
                .anyMatch(img -> img.getImageId().equals(imageId));
        assertTrue(found, "应该在列表中找到测试图片");
        log.info("✅ 找到测试图片: {}", imageId);

        log.info("\n========================================");
        log.info("✅ 所有测试通过！");
        log.info("========================================");
    }

    /**
     * 只测试列表接口
     */
    @Test
    @DisplayName("测试图像列表接口")
    void testImageList() {
        log.info("测试图像列表接口");

        // 不带状态筛选
        ImageListResponse response1 = imageService.listImages(1, 10, null);
        assertNotNull(response1, "响应不应为空");
        assertNotNull(response1.getResults(), "结果列表不应为空");

        log.info("Total: {}", response1.getTotal());
        log.info("Page: {}", response1.getPage());
        log.info("Size: {}", response1.getSize());
        log.info("Results Count: {}", response1.getResults().size());

        // 带状态筛选
        ImageListResponse response2 = imageService.listImages(1, 10, ResourceStatus.AVAILABLE);
        assertNotNull(response2, "响应不应为空");

        log.info("AVAILABLE Status Total: {}", response2.getTotal());
    }
}
