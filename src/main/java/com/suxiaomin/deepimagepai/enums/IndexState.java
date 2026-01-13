package com.suxiaomin.deepimagepai.enums;

/**
 * 索引状态枚举（Redis 过程控制）
 * 用于描述"系统现在在处理什么"
 */
public enum IndexState {
    /**
     * 初始状态
     */
    INIT,

    /**
     * OCR 处理中
     */
    OCR_RUNNING,

    /**
     * OCR 完成
     */
    OCR_DONE,

    /**
     * 等待生成向量
     */
    VECTOR_PENDING,

    /**
     * 向量生成完成
     */
    VECTOR_DONE,

    /**
     * 已写入 ES
     */
    INDEXED,

    /**
     * 索引失败
     */
    INDEX_FAILED
}
