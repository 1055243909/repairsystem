import request from '@/utils/request'

export const chatAPI = {
  // 发送消息
  sendMessage(messageData) {
    console.log('API - 发送消息:', messageData)
    return request.post('/chat/send', messageData, {
      params: {
        senderId: messageData.senderId
      }
    })
  },

  // 获取聊天记录
  getChatHistory(repairId, userId) {
    return request.get(`/chat/history/${repairId}?userId=${userId}`)
  },

  // 获取用户的所有聊天会话
  getUserChatSessions(userId) {
    return request.get(`/chat/sessions?userId=${userId}`)
  },

  // 标记消息为已读
  markMessagesAsRead(repairId, userId) {
    return request.post(`/chat/mark-read/${repairId}?userId=${userId}`)
  },

  // 获取未读消息总数
  getUnreadCount(userId) {
    return request.get(`/chat/unread-count?userId=${userId}`)
  },

  // 获取特定报修单的未读消息数
  getUnreadCountByRepair(repairId, userId) {
    return request.get(`/chat/unread-count/${repairId}?userId=${userId}`)
  }
}
