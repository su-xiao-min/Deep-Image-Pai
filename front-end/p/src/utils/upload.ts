// src/utils/upload.ts
// OSS 上传工具

import type { PresignResponse } from '../api/types'

/**
 * 上传文件到 OSS
 * @param presignData 预签名数据
 * @param file 文件对象
 * @param onProgress 上传进度回调
 * @returns Promise<void>
 */
export const uploadToOss = async (
  presignData: PresignResponse,
  file: File,
  onProgress?: (progress: number) => void
): Promise<void> => {
  return new Promise((resolve, reject) => {
    const xhr = new XMLHttpRequest()

    // 监听上传进度
    xhr.upload.addEventListener('progress', (e) => {
      if (e.lengthComputable && onProgress) {
        const progress = Math.round((e.loaded / e.total) * 100)
        onProgress(progress)
      }
    })

    // 监听上传完成
    xhr.addEventListener('load', () => {
      if (xhr.status === 200) {
        resolve()
      } else {
        reject(new Error(`上传失败，状态码：${xhr.status}`))
      }
    })

    // 监听上传错误
    xhr.addEventListener('error', () => {
      reject(new Error('网络错误，上传失败'))
    })

    // 监听上传超时
    xhr.addEventListener('timeout', () => {
      reject(new Error('上传超时'))
    })

    // 发送 PUT 请求到 OSS
    xhr.open('PUT', presignData.upload_url)
    xhr.setRequestHeader('Content-Type', file.type)
    xhr.timeout = 60000 // 60 秒超时
    xhr.send(file)
  })
}

/**
 * 从预签名 URL 中提取最终的文件 URL
 * @param presignUrl 预签名 URL
 * @returns 最终的文件 URL（不含查询参数）
 */
export const extractFinalUrl = (presignUrl: string): string => {
  return presignUrl.split('?')[0]
}
