// src/api/image.ts
// 图像相关 API 接口

import request from '@/utils/request'
import type {
  PresignResponse,
  ImageMetadata,
  UploadConfirmResponse,
  MetadataResponse,
  ImageDetail,
  SearchResponse
} from '@/api/types'

/**
 * 生成 OSS 预签名 URL
 * @param filename 文件名
 * @param contentType 文件类型
 * @returns Promise<PresignResponse>
 */
export const generatePresignedUrl = (filename: string, contentType: string) => {
  return request.post<PresignResponse>('/image/presign', {
    filename,
    content_type: contentType
  })
}

/**
 * 确认上传
 * @param imageId 图像 ID
 * @returns Promise<UploadConfirmResponse>
 */
export const confirmUpload = (imageId: string) => {
  return request.post<UploadConfirmResponse>('/image/upload-confirm', {
    image_id: imageId
  })
}

/**
 * 提交元数据
 * @param metadata 元数据
 * @returns Promise<MetadataResponse>
 */
export const submitMetadata = (metadata: ImageMetadata) => {
  return request.post<MetadataResponse>('/image/metadata', metadata)
}

/**
 * 获取图像列表
 * @param params 查询参数
 * @returns Promise<SearchResponse>
 */
export const getImageList = (params: {
  page: number
  size: number
  status?: string
}) => {
  return request.get<SearchResponse>('/image/list', { params })
}

/**
 * 获取图像详情
 * @param imageId 图像 ID
 * @returns Promise<ImageDetail>
 */
export const getImageDetail = (imageId: string) => {
  return request.get<ImageDetail>(`/image/${imageId}`)
}
