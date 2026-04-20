import request from '../utils/request'

export const authAPI = {
  // 用户登录
  login(loginData) {
    return request.post('/auth/login', loginData)
  }
}
