import request from '@/utils/request'

export const authApis = {
  register: (data) => request.post('/auth/register', data),
  login: (data) => request.post('/auth/login', data),
  refresh: (refreshToken) => request.post('/auth/refresh', { refreshToken }),
  logout: (refreshToken) => request.post('/auth/logout', { refreshToken }),
  me: () => request.get('/auth/me'),
  updateProfile: (data) => request.put('/auth/profile', data),
  changePassword: (data) => request.put('/auth/password', data)
}
