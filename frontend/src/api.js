/** 前端统一 API 封装：自动附带匿名客户端 ID，统一解包后端响应。 */
const CLIENT_KEY = 'cqu-news-client-id'
let clientId = localStorage.getItem(CLIENT_KEY)
if (!clientId) {
  clientId = 'c-' + (crypto.randomUUID ? crypto.randomUUID().replace(/-/g, '').slice(0, 24)
    : Math.random().toString(36).slice(2, 26))
  localStorage.setItem(CLIENT_KEY, clientId)
}

export async function api(path, options = {}) {
  const url = path.startsWith('/api/') ? path : '/api/' + path.replace(/^\//, '')
  const response = await fetch(url, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      'X-Client-Id': clientId,
      ...(options.headers || {})
    }
  })
  const payload = await response.json().catch(() => ({ code: -1, message: '响应解析失败' }))
  if (payload.code !== 0 || !response.ok) {
    throw new Error(payload.message || `请求失败 (${response.status})`)
  }
  return payload.data
}

export const getNews = (params) => api('news?' + new URLSearchParams(params))
export const getNewsDetail = (id) => api(`news/${id}`)
export const getRelated = (id, limit = 5) => api(`news/${id}/recommend?limit=${limit}`)
export const getRecent = (days = 30) => api(`news/recent?days=${days}`)
export const getFavorites = (page = 0, size = 12) => api(`news/favorites?page=${page}&size=${size}`)
export const getHistory = (page = 0, size = 12) => api(`news/history?page=${page}&size=${size}`)
export const toggleFavorite = (id) => api(`news/${id}/favorite`, { method: 'POST' })
export const getStats = () => api('stats/overview')
export const getCrawlStatus = () => api('crawl/status')
export const getCrawlLogs = () => api('crawl/logs')
export const runCrawl = () => api('crawl/run', { method: 'POST' })
export const suggest = (q) => api('news/suggest?q=' + encodeURIComponent(q))

/** 校内图片统一走后端代理，避免防盗链与混合内容问题。 */
export function proxied(src) {
  if (!src) return ''
  return '/api/media/image?url=' + encodeURIComponent(src)
}
