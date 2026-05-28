import request from '@/utils/request'

export const authApis = {
  register: (data) => request.post('/auth/register', data),
  login: (data) => request.post('/auth/login', data),
  refresh: (refreshToken) => request.post('/auth/refresh', { refreshToken }),
  me: () => request.get('/auth/me')
}
