import { message } from 'ant-design-vue'
import type { Router } from 'vue-router'
import { useAuthStore } from '../stores/auth'

/**
 * 认证过期事件名称
 */
export const AUTH_EXPIRED_EVENT = 'auth:expired'

/**
 * 防抖状态：避免短时间内多次触发处理
 */
let isHandling401 = false
let handleTimer: ReturnType<typeof setTimeout> | null = null

/**
 * 获取登录页路径
 */
const getLoginPath = (): string => {
  const currentPath = window.location.pathname
  const loginPath = '/admin/auth/login'
  
  // 避免在登录页本身触发跳转循环
  if (currentPath === loginPath) {
    return ''
  }
  
  // 保存当前路径用于登录后重定向
  const redirect = currentPath === '/' ? '/admin/dashboard' : currentPath
  return `${loginPath}?redirect=${encodeURIComponent(redirect)}`
}

/**
 * 处理认证过期事件
 * 清除管理端认证信息并跳转到登录页
 */
const handleAuthExpired = (router: Router): void => {
  // 防抖：避免并发请求触发多次处理
  if (isHandling401) {
    return
  }
  isHandling401 = true

  // 清除之前的定时器
  if (handleTimer) {
    clearTimeout(handleTimer)
  }

  try {
    // 清除认证信息
    useAuthStore().clearSession()

    // 提示用户
    message.warning('登录已过期，请重新登录')

    // 计算登录页路径
    const loginPath = getLoginPath()
    if (loginPath) {
      router.push(loginPath)
    }
  } finally {
    // 500ms 后重置防抖状态，避免影响后续正常登录流程
    handleTimer = setTimeout(() => {
      isHandling401 = false
    }, 500)
  }
}

/**
 * 派发认证过期事件
 * 供请求层调用
 */
export const dispatchAuthExpired = (): void => {
  window.dispatchEvent(new CustomEvent(AUTH_EXPIRED_EVENT))
}

/**
 * 初始化认证过期事件监听
 * 在应用启动时调用
 */
export const setupAuthExpiredHandler = (router: Router): void => {
  window.addEventListener(AUTH_EXPIRED_EVENT, () => {
    handleAuthExpired(router)
  })
}
