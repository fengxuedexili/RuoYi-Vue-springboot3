/**
 * 后端地址与静态资源地址处理
 */
const rawBase = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

/** 去掉结尾斜杠；生产环境配置为 '/' 时结果为空字符串（同源） */
export const API_BASE_URL = rawBase.replace(/\/+$/, '')

/**
 * 拼接后端静态资源地址（/profile/upload/...）
 * 已是完整 http(s) 地址或 data: 时原样返回
 */
export function resolveAssetUrl(path) {
  if (!path) return ''
  // Windows 上传返回的路径可能含反斜杠，统一转为斜杠
  const normalized = String(path).replace(/\\/g, '/')
  if (/^(https?:)?\/\//i.test(normalized) || normalized.startsWith('data:')) return normalized
  return API_BASE_URL + (normalized.startsWith('/') ? normalized : '/' + normalized)
}

/** 图片加载失败时的占位图 */
export const FALLBACK_IMAGE = new URL('../assets/picture/proc-none.png', import.meta.url).href
