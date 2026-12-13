/**
 * Token 存储管理
 * 统一管理管理端 token 的存取
 */

/** 存储键常量 */
const TOKEN_KEY = 'jay_boot_auth_token'

/**
 * 获取 token
 */
export const getToken = (): string => localStorage.getItem(TOKEN_KEY) ?? ''

/**
 * 设置 token
 */
export const setToken = (token: string): void => {
  localStorage.setItem(TOKEN_KEY, token)
}

/**
 * 清除 token
 */
export const clearToken = (): void => {
  localStorage.removeItem(TOKEN_KEY)
}

/**
 * 检查是否已登录（有 token）
 */
export const hasToken = (): boolean => Boolean(getToken())
