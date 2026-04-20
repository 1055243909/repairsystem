<template>
  <div class="chat-window" v-if="currentSession">
    <div class="chat-header">
      <h3>
        与 {{ currentSession.otherUser.name }} 的对话
        <el-tag v-if="currentSession.unreadCount > 0" type="danger" size="small">
          {{ currentSession.unreadCount }} 条未读
        </el-tag>
      </h3>
      <div class="repair-info">
        <span class="repair-title">报修: {{ currentSession.repair.title }}</span>
        <el-tag :type="getStatusType(currentSession.repair.status)" size="small">
          {{ getStatusText(currentSession.repair.status) }}
        </el-tag>
      </div>
    </div>

    <div class="chat-content">
      <!-- 消息列表 -->
      <div class="message-list" ref="messageList">
        <div
            v-for="message in messages"
            :key="message.id"
            :class="['message-item', message.sender.id === currentUser.id ? 'own-message' : 'other-message']"
        >
          <div class="message-avatar">
            <el-avatar :size="32">
              {{ message.sender.name.charAt(0) }}
            </el-avatar>
          </div>
          <div class="message-content">
            <div class="message-sender">{{ message.sender.name }}</div>
            <div class="message-bubble">
              <div class="message-text">{{ message.content }}</div>
              <div class="message-time">
                {{ formatTime(message.sendTime) }}
              </div>
            </div>
          </div>
        </div>

        <div v-if="messages.length === 0" class="no-messages">
          <p>暂无消息，开始对话吧</p>
        </div>
      </div>

      <!-- 消息输入框 -->
      <div class="message-input">
        <el-input
            v-model="newMessage"
            type="textarea"
            :rows="3"
            placeholder="输入消息..."
            @keydown.enter.prevent="handleKeydown"
        >
        </el-input>
        <div class="input-actions">
          <el-button
              type="primary"
              @click="sendMessage"
              :disabled="!newMessage.trim()"
              :loading="sending"
          >
            发送
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { useChatStore } from '@/stores/chat'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

export default {
  name: 'ChatWindow',
  props: {
    currentSession: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      messages: [],
      newMessage: '',
      sending: false
    }
  },
  computed: {
    currentUser() {
      const userStore = useUserStore()
      return userStore.userInfo
    }
  },
  watch: {
    currentSession: {
      immediate: true,
      handler(newSession) {
        if (newSession) {
          console.log('ChatWindow - 会话变化:', newSession)
          this.loadMessages()
          this.markAsRead()
        }
      }
    }
  },
  methods: {
    async loadMessages() {
      if (!this.currentSession) return

      console.log('加载消息，当前会话:', this.currentSession)
      try {
        // 直接从当前会话中获取消息
        this.messages = this.currentSession.messages || []
        console.log('加载到的消息:', this.messages)

        // 滚动到底部
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      } catch (error) {
        console.error('加载消息失败:', error)
        ElMessage.error('加载消息失败')
      }
    },

    handleKeydown(event) {
      if (event.ctrlKey || event.metaKey) {
        // Ctrl+Enter 换行
        this.newMessage += '\n'
      } else {
        // Enter 发送
        this.sendMessage()
      }
    },

    async sendMessage() {
      if (!this.newMessage.trim() || !this.currentSession) return

      this.sending = true
      try {
        const chatStore = useChatStore()
        const messageData = {
          repairId: this.currentSession.repair.id,
          receiverId: this.currentSession.otherUser.id,
          content: this.newMessage.trim()
        }

        console.log('发送消息参数:', {
          messageData,
          senderId: this.currentUser.id
        })

        // 调用发送消息API
        await chatStore.sendMessage({
          ...messageData,
          senderId: this.currentUser.id
        })

        this.newMessage = ''

        // 重新加载会话列表来更新消息
        await chatStore.fetchChatSessions(this.currentUser.id)

        // 更新当前会话的消息
        const updatedSessions = chatStore.chatSessions
        const updatedSession = updatedSessions.find(
            session => session.repair.id === this.currentSession.repair.id
        )

        if (updatedSession) {
          this.messages = updatedSession.messages || []
          this.scrollToBottom()
        }

        ElMessage.success('消息发送成功')
      } catch (error) {
        console.error('发送消息详细错误:', error)
        ElMessage.error('发送消息失败: ' + (error.response?.data || error.message || '未知错误'))
      } finally {
        this.sending = false
      }
    },

    async markAsRead() {
      if (!this.currentSession) return

      try {
        const chatStore = useChatStore()
        await chatStore.markAsRead(this.currentSession.repair.id, this.currentUser.id)
      } catch (error) {
        console.error('标记已读失败:', error)
      }
    },

    scrollToBottom() {
      this.$nextTick(() => {
        const container = this.$refs.messageList
        if (container) {
          container.scrollTop = container.scrollHeight
        }
      })
    },

    formatTime(timeString) {
      if (!timeString) return ''
      const date = new Date(timeString)
      return date.toLocaleTimeString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit'
      })
    },

    getStatusText(status) {
      const statusMap = {
        'PENDING': '待审批',
        'APPROVED': '待处理',
        'REJECTED': '已拒绝',
        'IN_PROGRESS': '维修中',
        'COMPLETED': '已完成',
        'CANCELLED': '已取消'
      }
      return statusMap[status] || status
    },

    getStatusType(status) {
      const typeMap = {
        'PENDING': 'warning',
        'APPROVED': 'info',
        'REJECTED': 'danger',
        'IN_PROGRESS': 'primary',
        'COMPLETED': 'success',
        'CANCELLED': 'info'
      }
      return typeMap[status] || 'info'
    }
  }
}
</script>

<style scoped>
.chat-window {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: white;
}

.chat-header {
  padding: 16px;
  border-bottom: 1px solid #e4e7ed;
  background: #fafafa;
}

.chat-header h3 {
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.repair-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.repair-title {
  font-size: 14px;
  color: #606266;
}

.chat-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.message-list {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message-item {
  display: flex;
  align-items: flex-start;
}

.own-message {
  justify-content: flex-end;
}

.own-message .message-content {
  align-items: flex-end;
}

.other-message {
  justify-content: flex-start;
}

.other-message .message-content {
  align-items: flex-start;
}

.message-avatar {
  margin: 0 8px;
}

.message-content {
  display: flex;
  flex-direction: column;
  max-width: 70%;
}

.message-sender {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.message-bubble {
  padding: 8px 12px;
  border-radius: 8px;
  position: relative;
}

.own-message .message-bubble {
  background: #409eff;
  color: white;
}

.other-message .message-bubble {
  background: #f5f5f5;
  color: #333;
}

.message-text {
  margin-bottom: 4px;
  word-wrap: break-word;
}

.message-time {
  font-size: 12px;
  opacity: 0.7;
}

.no-messages {
  text-align: center;
  color: #909399;
  padding: 40px;
}

.message-input {
  padding: 16px;
  border-top: 1px solid #e4e7ed;
  background: #fafafa;
}

.input-actions {
  margin-top: 8px;
  display: flex;
  justify-content: flex-end;
}
</style>
