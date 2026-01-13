package com.suxiaomin.deepimagepai.mapper;

import com.suxiaomin.deepimagepai.entity.Image;
import com.suxiaomin.deepimagepai.enums.ResourceStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Image Mapper 接口
 */
@Mapper
public interface ImageMapper {

    /**
     * 插入图像记录
     */
    int insert(Image image);

    /**
     * 根据 ID 更新图像记录
     */
    int updateById(Image image);

    /**
     * 根据 ID 查询图像
     */
    Image selectById(@Param("imageId") String imageId);

    /**
     * 分页查询图像列表
     */
    List<Image> selectByPageAndStatus(
            @Param("status") ResourceStatus status,
            @Param("offset") int offset,
            @Param("limit") int limit
    );

    /**
     * 统计指定状态的图像数量
     */
    int countByStatus(@Param("status") ResourceStatus status);

    /**
     * 更新资源状态
     */
    int updateStatus(@Param("imageId") String imageId, @Param("status") ResourceStatus status);

    /**
     * 更新 OCR 结果
     */
    int updateOcrDetail(@Param("imageId") String imageId, @Param("ocrDetail") String ocrDetail);
}
