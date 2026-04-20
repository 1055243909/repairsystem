<template>
  <div class="chat-session-list">
    <div class="session-header">
      <h3>消息列表</h3>
      <el-badge :value="unreadCount" :max="99" v-if="unreadCount > 0">
        <el-button type="primary" text @click="refreshSessions">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </el-badge>
    </div>

    <div class="session-list">
      <div
        v-for="session in chatSessions"
        :key="session.repair.id"
        :class="['session-item', { active: currentSession?.repair?.id === session.repair.id }]"
        @click="selectSession(session)"
      >
        <div class="session-avatar">
          <el-avatar :size="40" :src="session.otherUser.avatar">
            {{ session.otherUser.name.charAt(0) }}
          </el-avatar>
        </div>
        <div class="session-info">
          <div class="session-title">
            <span class="user-name">{{ session.otherUser.name }}</span>
            <span class="repair-title">{{ session.repair.title }}</span>
          </div>
          <div class="session-preview">
            <span class="last-message">
              {{ getLastMessage(session) }}
            </span>
            <span class="unread-badge" v-if="session.unreadCount > 0">
              {{ session.unreadCount }}
            </span>
          </div>
        </div>
      </div>

      <div v-if="chatSessions.length === 0" class="empty-state">
        <el-empty description="暂无聊天会话" />
      </div>
    </div>
  </div>
</template>

<script>
import { useChatStore } from '@/stores/chat'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

export default {
  name: 'ChatSessionList',
  props: {
    currentSession: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      loading: false
    }
  },
  computed: {
    chatSessions() {
      const chatStore = useChatStore()
      return chatStore.chatSessions
    },
    unreadCount() {
      const chatStore = useChatStore()
      return chatStore.unreadCount
    },
    currentUser() {
      const userStore = useUserStore()
      return userStore.userInfo
    }
  },
  mounted() {
    this.loadSessions()
  },
  methods: {
    async loadSessions() {
      if (!this.currentUser) return

      this.loading = true
      try {
        const chatStore = useChatStore()
        await chatStore.fetchChatSessions(this.currentUser.id)
        await chatStore.fetchUnreadCount(this.currentUser.id)
      } catch (error) {
        ElMessage.error('加载会话列表失败')
      } finally {
        this.loading = false
      }
    },

    async refreshSessions() {
      await this.loadSessions()
      ElMessage.success('已刷新')
    },

    selectSession(session) {
      this.$emit('session-selected', session)
    },

    getLastMessage(session) {
      if (!session.messages || session.messages.length === 0) {
        return '暂无消息'
      }
      const lastMessage = session.messages[session.messages.length - 1]
      return lastMessage.content.length > 20
        ? lastMessage.content.substring(0, 20) + '...'
        : lastMessage.content
    }
  }
}
</script>

<style scoped>
.chat-session-list {
  height: 100%;
  border-right: 1px solid #e4e7ed;
  background: #fafafa;
}

.session-header {
  padding: 16px;
  border-bottom: 1px solid #e4e7ed;
  background: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.session-list {
  height: calc(100% - 73px);
  overflow-y: auto;
}

.session-item {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  display: flex;
  align-items: center;
  background: white;
  transition: background-color 0.2s;
}

.session-item:hover {
  background: #f5f7fa;
}

.session-item.active {
  background: #ecf5ff;
  border-right: 3px solid #409eff;
}

.session-avatar {
  margin-right: 12px;
}

.session-info {
  flex: 1;
  min-width: 0;
}

.session-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.user-name {
  font-weight: bold;
  color: #303133;
}

.repair-title {
  font-size: 12px;
  color: #909399;
  background: #f5f5f5;
  padding: 2px 6px;
  border-radius: 4px;
}

.session-preview {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.last-message {
  font-size: 12px;
  color: #606266;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
}

.unread-badge {
  background: #f56c6c;
  color: white;
  border-radius: 10px;
  padding: 2px 6px;
  font-size: 12px;
  min-width: 18px;
  text-align: center;
}

.empty-state {
  padding: 40px 20px;
  text-align: center;
  color: #909399;
}
</style>
