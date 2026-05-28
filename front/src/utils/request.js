import axios from 'axios'
import { currentConfig } from '@/config'
import { ElMessage } from 'element-plus'

const CLIENT_VERSION = '2026-04-09-cors-fix'

// 创建axios实例
const service = axios.create({
  baseURL: currentConfig.baseURL,
  timeout: currentConfig.timeout,
  withCredentials: currentConfig.withCredentials
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 在发送请求之前做些什么
    // 可以在这里添加token等认证信息
    // config.headers['Authorization'] = 'Bearer ' + getToken()
    config.headers['X-GoC-Client-Version'] = CLIENT_VERSION
    return config
  },
  error => {
    // 对请求错误做些什么
    ElMessage.error('请求超时')
    console.error('Request Error:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    // 对响应数据做点什么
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
    // 对响应错误做点什么
    console.error('Response Error:', error)
    
    if (error.response) {
      switch (error.response.status) {
        case 401:
          ElMessage.error('未授权，请重新登录')
          // 跳转到登录页
          break
        case 403:
          ElMessage.error('拒绝访问')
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

export default service
