import request from '../utils/request'

export const profileAPI = {
  getProfile(userId) {
    return request.get(`/users/${userId}/profile`)
  },

  updateProfile(userId, payload) {
    return request.put(`/users/${userId}/profile`, payload)
  }
}

