// 环境配置
const normalizeBaseURL = (value, fallback) => {
  const baseURL = value || fallback
  return baseURL.endsWith('/') ? baseURL.slice(0, -1) : baseURL
}

const config = {
  development: {
    baseURL: normalizeBaseURL(process.env.VUE_APP_API_BASE_URL, '/api'),
    timeout: 10000,
    withCredentials: false,
    proxyTarget: process.env.VUE_APP_DEV_PROXY_TARGET || 'http://localhost:8088'
  },
  production: {
    baseURL: normalizeBaseURL(process.env.VUE_APP_API_BASE_URL, '/api'),
    timeout: 15000,
    withCredentials: false
  }
}

// 根据环境获取配置
export const getConfig = () => {
  const env = process.env.NODE_ENV || 'development'
  return config[env] || config.development
}

// 导出当前环境配置
export const currentConfig = getConfig()

export default currentConfig
