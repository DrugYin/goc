# Request.js 使用文档

## 概述
`request.js` 是基于 axios 封装的 HTTP 请求工具，提供了统一的请求拦截、响应处理和错误处理机制。

## 快速开始

### 1. 基本使用

```javascript
import request from '@/utils/request'

// GET 请求
request.get('/api/users')
  .then(response => {
    console.log(response.data)
  })
  .catch(error => {
    console.error(error)
  })

// POST 请求
request.post('/api/users', {
  name: 'John',
  email: 'john@example.com'
})
```

### 2. API 调用示例

```javascript
// 查询题目列表
export function getProblemList(params) {
  return request.get('/problem', { params })
}

// 根据ID获取题目详情
export function getProblemById(id) {
  return request.get(`/problem/${id}`)
}

// 创建新题目
export function createProblem(data) {
  return request.post('/problem', data)
}

// 更新题目
export function updateProblem(id, data) {
  return request.put(`/problem/${id}`, data)
}

// 删除题目
export function deleteProblem(id) {
  return request.delete(`/problem/${id}`)
}
```

## 配置说明

### 环境配置
根据不同的环境自动切换配置：

- **开发环境** (`development`)
  - baseURL: `http://localhost:8088`
  - timeout: 10000ms
  - withCredentials: false

- **生产环境** (`production`)
  - baseURL: 待定（部署时设置）
  - timeout: 15000ms
  - withCredentials: true

### 自定义配置

```javascript
import request from '@/utils/request'

// 自定义请求配置
request({
  method: 'get',
  url: '/api/data',
  timeout: 5000,
  headers: {
    'X-Custom-Header': 'value'
  }
})
```

## 响应格式

### 成功响应
```javascript
{
  code: 200,        // 状态码
  success: true,    // 成功标志
  data: {},         // 响应数据
  message: '操作成功' // 消息
}
```

### 错误响应
```javascript
{
  code: 500,        // 错误码
  success: false,   // 成功标志
  message: '服务器错误' // 错误消息
}
```

## 错误处理

### 自动错误处理
- HTTP 状态码错误（401, 403, 404, 500等）
- 网络连接错误
- 请求超时错误

### 手动错误处理
```javascript
request.get('/api/data')
  .then(response => {
    // 业务逻辑处理
    if (response.code === 200) {
      // 处理成功数据
    } else {
      // 处理业务错误
      console.error(response.message)
    }
  })
  .catch(error => {
    // 处理网络或系统错误
    console.error('请求失败:', error)
  })
```

## 拦截器

### 请求拦截器
在发送请求前执行，可用于：
- 添加认证 token
- 设置请求头
- 记录请求日志

```javascript
// 示例：添加认证token
service.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})
```

### 响应拦截器
在收到响应后执行，可用于：
- 统一处理响应数据
- 错误状态码处理
- 自动重试机制

## 实用工具方法

### 1. 并发请求
```javascript
import request from '@/utils/request'

// 并发多个请求
Promise.all([
  request.get('/api/users'),
  request.get('/api/posts')
]).then(([users, posts]) => {
  console.log('用户数据:', users)
  console.log('文章数据:', posts)
})
```

### 2. 请求取消
```javascript
import request from '@/utils/request'

const CancelToken = axios.CancelToken
const source = CancelToken.source()

// 发送可取消的请求
request.get('/api/data', {
  cancelToken: source.token
})

// 取消请求
source.cancel('请求被用户取消')
```

### 3. 上传文件
```javascript
const formData = new FormData()
formData.append('file', file)
formData.append('name', 'filename')

request.post('/api/upload', formData, {
  headers: {
    'Content-Type': 'multipart/form-data'
  }
})
```

## 最佳实践

### 1. API 统一管理
建议在 `src/api` 目录下按模块组织 API：

```javascript
// src/api/problem.js
import request from '@/utils/request'

export const problemApi = {
  // 获取题目列表
  getList: (params) => request.get('/problem', { params }),
  
  // 获取题目详情
  getDetail: (id) => request.get(`/problem/${id}`),
  
  // 创建题目
  create: (data) => request.post('/problem', data),
  
  // 更新题目
  update: (id, data) => request.put(`/problem/${id}`, data),
  
  // 删除题目
  delete: (id) => request.delete(`/problem/${id}`)
}
```

### 2. 错误处理策略
```javascript
// 统一的错误处理函数
function handleApiError(error) {
  if (error.response) {
    // 服务器返回错误
    switch (error.response.status) {
      case 401:
        // 跳转到登录页
        router.push('/login')
        break
      case 403:
        // 显示权限不足提示
        ElMessage.error('权限不足')
        break
      default:
        ElMessage.error(error.response.data.message || '请求失败')
    }
  } else {
    // 网络错误
    ElMessage.error('网络连接失败')
  }
}

// 使用示例
problemApi.getList(params)
  .then(handleSuccess)
  .catch(handleApiError)
```

### 3. 请求重试机制
```javascript
// 简单的重试函数
function requestWithRetry(apiCall, maxRetries = 3) {
  return new Promise((resolve, reject) => {
    const attempt = (retryCount) => {
      apiCall()
        .then(resolve)
        .catch(error => {
          if (retryCount < maxRetries) {
            console.log(`请求失败，第${retryCount + 1}次重试...`)
            setTimeout(() => attempt(retryCount + 1), 1000 * retryCount)
          } else {
            reject(error)
          }
        })
    }
    attempt(0)
  })
}

// 使用重试机制
requestWithRetry(() => problemApi.getList(params))
```

## 常见问题

### Q: 如何修改默认超时时间？
A: 在对应的环境配置文件中修改 `timeout` 值。

### Q: 如何添加自定义请求头？
A: 在请求拦截器中添加，或直接在请求配置中设置。

### Q: 如何处理跨域问题？
A: 开发环境通过 `vue.config.js` 中的 proxy 配置解决，生产环境需要后端配置 CORS。

### Q: 如何取消正在进行的请求？
A: 使用 axios 的 CancelToken 机制。

## 版本信息

- 基于 axios: ^1.13.2
- 支持 Vue 3
- 支持 TypeScript

---

**注意**: 生产环境部署前，请务必更新 `.env.production` 文件中的 `VUE_APP_API_BASE_URL` 配置。