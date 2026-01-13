-- 文缘智汇 - 数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS deep_image_pai CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE deep_image_pai;

-- 创建 image 表
CREATE TABLE IF NOT EXISTS image (
    image_id VARCHAR(64) PRIMARY KEY COMMENT '图片唯一标识',
    title VARCHAR(255) COMMENT '图片标题（必填，但在初始创建时可为NULL，提交元数据时必须提供）',
    dynasty VARCHAR(50) COMMENT '朝代',
    author VARCHAR(100) COMMENT '作者',
    themes JSON COMMENT '主题标签，如["山水", "田园"]',
    image_url VARCHAR(512) NOT NULL COMMENT 'OSS 图片 URL',
    resource_status VARCHAR(32) NOT NULL COMMENT '资源状态：CREATED/UPLOADED_NO_METADATA/READY_FOR_OCR/AVAILABLE/FAILED/DELETED',
    raw_ocr_detail TEXT COMMENT 'OCR 原始结果',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    INDEX idx_status (resource_status),
    INDEX idx_dynasty (dynasty),
    INDEX idx_author (author),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文物图像表';
