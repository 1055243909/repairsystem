import request from '../utils/request'

export const announcementAPI = {
  // 获取活跃公告
  getActiveAnnouncements() {
    return request.get('/announcements/active')
  },

  // 获取所有公告（管理员）
  getAllAnnouncements() {
    return request.get('/announcements/admin/all')
  },

  // 创建公告
  createAnnouncement(announcementData) {
    return request.post('/announcements', announcementData)
  },

  // 更新公告
  updateAnnouncement(id, announcementData) {
    return request.put(`/announcements/${id}`, announcementData)
  },

  // 删除公告
  deleteAnnouncement(id) {
    return request.delete(`/announcements/${id}`)
  },

  // 获取公告详情
  getAnnouncement(id) {
    return request.get(`/announcements/${id}`)
  }
}
