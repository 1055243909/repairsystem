import request from '../utils/request'

export const userManagementAPI = {
  // 获取所有用户
  getAllUsers() {
    return request.get('/admin/users')
  },

  // 根据角色获取用户
  getUsersByRole(role) {
    return request.get(`/admin/users/role/${role}`)
  },

  // 创建用户
  createUser(userData) {
    return request.post('/admin/users', userData)
  },

  // 更新用户
  updateUser(userId, userData) {
    return request.put(`/admin/users/${userId}`, userData)
  },

  // 删除用户
  deleteUser(userId) {
    return request.delete(`/admin/users/${userId}`)
  },

  // 获取用户详情
  getUserById(userId) {
    return request.get(`/admin/users/${userId}`)
  }
}
