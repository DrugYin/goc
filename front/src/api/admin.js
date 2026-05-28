import request from '@/utils/request'

export const adminApis = {
  getUsers: () => request.get('/admin/users'),
  deleteUser: (id) => request.delete(`/admin/users/${id}`),
  updateUserStatus: (id, status) => request.put(`/admin/users/${id}/status`, { status }),
  updateUserRoles: (id, roleIds) => request.put(`/admin/users/${id}/roles`, { roleIds }),
  resetUserPassword: (id, password) => request.put(`/admin/users/${id}/password`, { password }),
  getRoles: () => request.get('/admin/roles'),
  createRole: (data) => request.post('/admin/roles', data),
  updateRole: (data) => request.put('/admin/roles', data),
  deleteRole: (id) => request.delete(`/admin/roles/${id}`),
  getRoleRoutes: (id) => request.get(`/admin/roles/${id}/routes`),
  updateRoleRoutes: (id, routeIds) => request.put(`/admin/roles/${id}/routes`, { routeIds }),
  getRoutes: () => request.get('/admin/routes'),
  createRoute: (data) => request.post('/admin/routes', data),
  updateRoute: (data) => request.put('/admin/routes', data),
  deleteRoute: (id) => request.delete(`/admin/routes/${id}`),
  getRouteComponents: () => request.get('/admin/routes/components'),
  getConfigs: () => request.get('/admin/configs'),
  updateConfig: (data) => request.put('/admin/configs', data),
  getAuditLogs: () => request.get('/admin/audit-logs')
}
