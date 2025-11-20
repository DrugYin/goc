// 环境配置
const config = {
  development: {
    baseURL: process.env.VUE_APP_API_BASE_URL || 'http://localhost:8088',
    timeout: 10000,
    withCredentials: false
  },
  production: {
    baseURL: process.env.VUE_APP_API_BASE_URL || 'http://localhost:8088',
    timeout: 15000,
    withCredentials: true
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