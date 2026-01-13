/**
 * Axios 实例配置
 * 注意：真实的 API 接口定义在 api/ 目录下（api/image.ts, api/search.ts 等）
 * 此文件仅保留 axios 实例配置，用于 request.ts 拦截器配置
 */

import axios from 'axios';

// 创建 axios 实例
const api = axios.create({
  baseURL: '/api', // 后端 API 基础 URL
  timeout: 10000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json'
  }
});

export default api;
