// src/api/types.ts
// TypeScript 类型定义

/**
 * 资源状态枚举
 */
export enum ResourceStatus {
  CREATED = 'CREATED',
  UPLOADED_NO_METADATA = 'UPLOADED_NO_METADATA',
  READY_FOR_OCR = 'READY_FOR_OCR',
  AVAILABLE = 'AVAILABLE',
  FAILED = 'FAILED',
  DELETED = 'DELETED'
}

/**
 * 图像元数据接口
 */
export interface ImageMetadata {
  image_id: string
  url: string
  title: string
  dynasty?: string
  themes?: string[]
  author?: string
}

/**
 * 预签名 URL 响应接口
 */
export interface PresignResponse {
  image_id: string
  upload_url: string
  message?: string
}

/**
 * 确认上传响应接口
 */
export interface UploadConfirmResponse {
  image_id: string
  resource_status: ResourceStatus
  message?: string
}

/**
 * 元数据提交响应接口
 */
export interface MetadataResponse {
  image_id: string
  resource_status: ResourceStatus
  message?: string
}

/**
 * 图像详情接口
 */
export interface ImageDetail {
  image_id: string
  title: string
  dynasty?: string
  author?: string
  themes?: string[]
  image_url: string
  resource_status: ResourceStatus
  raw_ocr_detail?: string
  created_at: string
  updated_at: string
}

/**
 * 检索结果接口
 */
export interface SearchResult {
  image_id: string
  title: string
  dynasty?: string
  author?: string
  themes?: string[]
  image_url: string
  resource_status?: ResourceStatus  // 搜索结果可能不包含状态
  raw_ocr_detail?: string
  score: number
}

/**
 * 检索响应接口
 */
export interface SearchResponse {
  total: number
  page: number
  size: number
  results: SearchResult[]
}

/**
 * API 通用响应格式
 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

/**
 * 字段检索参数接口
 */
export interface FieldSearchParams {
  author?: string
  dynasty?: string
  themes?: string[]
  page: number
  size: number
}

/**
 * 自然语言检索参数接口
 */
export interface NlSearchParams {
  query: string
  page: number
  size: number
}
