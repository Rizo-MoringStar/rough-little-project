// 后端服务地址（与 src/utils/request.js 保持一致）
export const BASE_URL = 'http://localhost:8080'

/**
 * 把后端返回的相对文件路径（如 /files/download/xxx.jpg）补全为可直接访问的完整地址。
 * 已经是 http 开头的地址原样返回，空值返回空字符串。
 */
export function resolveUrl(url) {
  if (!url) return ''
  if (/^https?:\/\//i.test(url)) return url
  if (url.startsWith('/')) return BASE_URL + url
  return url
}

/**
 * 格式化后端 LocalDateTime（形如 2026-11-19T10:30:00 或带毫秒）为 2026-11-19 10:30:00
 */
export function formatDateTime(str) {
  if (!str) return ''
  return String(str).replace('T', ' ').slice(0, 19)
}

/**
 * 把字节数格式化为可读文本（B / KB / MB / GB）
 */
export function formatSize(bytes) {
  if (bytes == null || bytes === '') return '0 B'
  const n = Number(bytes)
  if (!n) return '0 B'
  if (n < 1024) return n + ' B'
  if (n < 1024 * 1024) return (n / 1024).toFixed(1) + ' KB'
  if (n < 1024 * 1024 * 1024) return (n / 1024 / 1024).toFixed(1) + ' MB'
  return (n / 1024 / 1024 / 1024).toFixed(2) + ' GB'
}

/** 从 localStorage 读取当前登录用户（读不到返回空对象） */
export function getCurrentUser() {
  try {
    return JSON.parse(localStorage.getItem('code_user') || '{}')
  } catch (e) {
    return {}
  }
}
