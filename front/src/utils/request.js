import axios from 'axios'
import { currentConfig } from '@/config'
import { ElMessage } from 'element-plus'
import { clearAuthSession, getAccessToken, getRefreshToken, setAccessToken } from '@/utils/auth'

const CLIENT_VERSION = '2026-04-09-cors-fix'
let refreshingPromise = null

// 创建axios实例
const service = axios.create({
  baseURL: currentConfig.baseURL,
  timeout: currentConfig.timeout,
  withCredentials: currentConfig.withCredentials
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    config.headers['X-GoC-Client-Version'] = CLIENT_VERSION
    const token = getAccessToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    ElMessage.error('请求超时')
    console.error('Request Error:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    // 根据你的后端响应格式调整
    if (res.code === 200 || res.success) {
      return res
    } else {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || 'Error'))
    }
  },
  error => {
    console.error('Response Error:', error)
    
    if (error.response) {
      switch (error.response.status) {
        case 401:
          return handleUnauthorized(error)
        case 403:
          ElMessage.error('拒绝访问')
          window.location.hash = '#/403'
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error('网络错误')
      }
    } else {
      ElMessage.error('网络连接失败')
    }
    
    return Promise.reject(error)
  }
)

const handleUnauthorized = async (error) => {
  const originalRequest = error.config
  const refreshToken = getRefreshToken()
  if (!refreshToken || originalRequest._retry || originalRequest.url?.includes('/auth/refresh')) {
    clearAuthSession()
    window.location.hash = '#/login'
    return Promise.reject(error)
  }

  originalRequest._retry = true
  try {
    if (!refreshingPromise) {
      refreshingPromise = axios.post(`${currentConfig.baseURL}/auth/refresh`, { refreshToken })
    }
    const response = await refreshingPromise
    refreshingPromise = null
    const data = response.data.data
    setAccessToken(data.accessToken)
    originalRequest.headers.Authorization = `Bearer ${data.accessToken}`
    return service(originalRequest)
  } catch (refreshError) {
    refreshingPromise = null
    clearAuthSession()
    window.location.hash = '#/login'
    return Promise.reject(refreshError)
  }
}

export default service
