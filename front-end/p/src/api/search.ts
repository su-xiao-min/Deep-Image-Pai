// src/api/search.ts
// 检索相关 API 接口

import request from '@/utils/request'
import type { SearchResponse, FieldSearchParams, NlSearchParams } from '@/api/types'

/**
 * 字段检索
 * @param params 检索参数
 * @returns Promise<SearchResponse>
 */
export const searchByFields = (params: FieldSearchParams) => {
  return request.get<SearchResponse>('/search', { params })
}

/**
 * 自然语言检索
 * @param params 检索参数
 * @returns Promise<SearchResponse>
 */
export const searchByNaturalLanguage = (params: NlSearchParams) => {
  return request.post<SearchResponse>('/search/nl', params)
}
