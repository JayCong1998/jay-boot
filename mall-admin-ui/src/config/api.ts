/**
 * API 配置
 * 用于配置 API 基础路径
 */

export interface ApiConfig {
  baseUrl: string
}

/**
 * 全局 API 配置
 * baseUrl: 后端服务地址
 */
export const apiConfig: ApiConfig = {
  baseUrl: import.meta.env.VITE_API_BASE_URL || '',
}
