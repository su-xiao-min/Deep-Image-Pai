package com.suxiaomin.deepimagepai.enums;

/**
 * 资源状态枚举（MySQL 持久化）
 * 用于描述"这张图片在业务上算不算成立"
 */
public enum ResourceStatus {
    /**
     * 初始状态（已生成 image_id）
     */
    CREATED,

    /**
     * 已上传到 OSS，未提交元数据
     */
    UPLOADED_NO_METADATA,

    /**
     * 元数据已校验，等待 OCR
     */
    READY_FOR_OCR,

    /**
     * 已完成索引，可检索
     */
    AVAILABLE,

    /**
     * 处理失败
     */
    FAILED,

    /**
     * 已删除
     */
    DELETED
}
