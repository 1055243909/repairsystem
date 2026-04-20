import request from '@/utils/request'

export const notificationAPI = {
  // 获取用户的所有通知
  getUserNotifications(userId) {
    return request.get(`/notifications/user/${userId}`)
  },

  // 获取用户的未读通知
  getUserUnreadNotifications(userId) {
    return request.get(`/notifications/user/${userId}/unread`)
  },

  // 获取通知统计信息
  getUserNotificationStats(userId) {
    return request.get(`/notifications/user/${userId}/stats`)
  },

  // 标记通知为已读
  markAsRead(notificationId, userId) {
    return request.post(`/notifications/${notificationId}/read?userId=${userId}`)
  },

  // 标记所有通知为已读
  markAllAsRead(userId) {
    return request.post(`/notifications/user/${userId}/read-all`)
  },

  // 删除通知
  deleteNotification(notificationId, userId) {
    return request.delete(`/notifications/${notificationId}?userId=${userId}`)
  },

  // 清空已读通知
  clearReadNotifications(userId) {
    return request.delete(`/notifications/user/${userId}/clear-read`)
  }
}
