import { defineStore } from 'pinia'
import { ref } from 'vue'
import { chatAPI } from '@/api/chat'

export const useChatStore = defineStore('chat', () => {
  const currentSession = ref(null)
  const chatSessions = ref([])
  const unreadCount = ref(0)
  const isLoading = ref(false)

  // 获取用户的所有聊天会话
  const fetchChatSessions = async (userId) => {
    isLoading.value = true
    try {
      const response = await chatAPI.getUserChatSessions(userId)
      chatSessions.value = response
      return response
    } catch (error) {
      console.error('获取聊天会话失败:', error)
      throw error
    } finally {
      isLoading.value = false
    }
  }

  // 获取聊天记录
  const fetchChatHistory = async (repairId, userId) => {
    try {
      const response = await chatAPI.getChatHistory(repairId, userId)
      return response
    } catch (error) {
      console.error('获取聊天记录失败:', error)
      throw error
    }
  }

  // 发送消息
  const sendMessage = async (messageData) => {
    console.log('Store - 发送消息:', messageData)
    try {
      const response = await chatAPI.sendMessage(messageData)
      console.log('Store - 发送消息响应:', response)
      return response
    } catch (error) {
      console.error('Store - 发送消息失败:', error)
      throw error
    }
  }

  // 标记消息为已读
  const markAsRead = async (repairId, userId) => {
    try {
      await chatAPI.markMessagesAsRead(repairId, userId)
      // 更新本地未读计数
      await fetchUnreadCount(userId)
    } catch (error) {
      console.error('标记已读失败:', error)
      throw error
    }
  }

  // 获取未读消息总数
  const fetchUnreadCount = async (userId) => {
    try {
      const response = await chatAPI.getUnreadCount(userId)
      unreadCount.value = response.unreadCount
      return response.unreadCount
    } catch (error) {
      console.error('获取未读消息数失败:', error)
      throw error
    }
  }

  // 设置当前会话
  const setCurrentSession = (session) => {
    currentSession.value = session
  }

  // 清空当前会话
  const clearCurrentSession = () => {
    currentSession.value = null
  }

  return {
    currentSession,
    chatSessions,
    unreadCount,
    isLoading,
    fetchChatSessions,
    fetchChatHistory,
    sendMessage,
    markAsRead,
    fetchUnreadCount,
    setCurrentSession,
    clearCurrentSession
  }
})
