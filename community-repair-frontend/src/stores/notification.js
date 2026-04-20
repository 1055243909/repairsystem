import { defineStore } from 'pinia'
import { ref } from 'vue'
import { notificationAPI } from '@/api/notification'

export const useNotificationStore = defineStore('notification', () => {
  const notifications = ref([])
  const unreadCount = ref(0)
  const totalCount = ref(0)
  const isLoading = ref(false)

  // 获取用户的所有通知
  const fetchUserNotifications = async (userId) => {
    isLoading.value = true
    try {
      const response = await notificationAPI.getUserNotifications(userId)
      notifications.value = response
      return response
    } catch (error) {
      console.error('获取通知失败:', error)
      throw error
    } finally {
      isLoading.value = false
    }
  }

  // 获取用户的未读通知
  const fetchUserUnreadNotifications = async (userId) => {
    try {
      const response = await notificationAPI.getUserUnreadNotifications(userId)
      return response
    } catch (error) {
      console.error('获取未读通知失败:', error)
      throw error
    }
  }

  // 获取通知统计信息
  const fetchNotificationStats = async (userId) => {
    try {
      const response = await notificationAPI.getUserNotificationStats(userId)
      unreadCount.value = response.unreadCount
      totalCount.value = response.totalCount
      return response
    } catch (error) {
      console.error('获取通知统计失败:', error)
      throw error
    }
  }

  // 标记通知为已读
  const markAsRead = async (notificationId, userId) => {
    try {
      await notificationAPI.markAsRead(notificationId, userId)
      // 更新本地状态
      const notification = notifications.value.find(n => n.id === notificationId)
      if (notification) {
        notification.status = 'READ'
      }
      // 更新统计信息
      await fetchNotificationStats(userId)
    } catch (error) {
      console.error('标记通知为已读失败:', error)
      throw error
    }
  }

  // 标记所有通知为已读
  const markAllAsRead = async (userId) => {
    try {
      await notificationAPI.markAllAsRead(userId)
      // 更新本地状态
      notifications.value.forEach(notification => {
        notification.status = 'READ'
      })
      // 更新统计信息
      await fetchNotificationStats(userId)
    } catch (error) {
      console.error('标记所有通知为已读失败:', error)
      throw error
    }
  }

  // 删除通知
  const deleteNotification = async (notificationId, userId) => {
    try {
      await notificationAPI.deleteNotification(notificationId, userId)
      // 更新本地状态
      notifications.value = notifications.value.filter(n => n.id !== notificationId)
      // 更新统计信息
      await fetchNotificationStats(userId)
    } catch (error) {
      console.error('删除通知失败:', error)
      throw error
    }
  }

  // 清空已读通知
  const clearReadNotifications = async (userId) => {
    try {
      await notificationAPI.clearReadNotifications(userId)
      // 更新本地状态
      notifications.value = notifications.value.filter(n => n.status === 'UNREAD')
      // 更新统计信息
      await fetchNotificationStats(userId)
    } catch (error) {
      console.error('清空已读通知失败:', error)
      throw error
    }
  }

  return {
    notifications,
    unreadCount,
    totalCount,
    isLoading,
    fetchUserNotifications,
    fetchUserUnreadNotifications,
    fetchNotificationStats,
    markAsRead,
    markAllAsRead,
    deleteNotification,
    clearReadNotifications
  }
})
