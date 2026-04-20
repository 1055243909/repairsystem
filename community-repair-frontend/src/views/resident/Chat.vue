<template>
  <div class="resident-chat">
    <div class="chat-header">
      <h3>消息中心 - 与维修工沟通</h3>
      <el-button type="primary" @click="refreshChat" :loading="chatStore.isLoading">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </div>

    <div class="chat-container">
      <el-row :gutter="0" class="chat-layout">
        <!-- 会话列表 -->
        <el-col :span="8" class="session-list-col">
          <div class="session-list-container">
            <div class="session-list-header">
              <h4>对话列表</h4>
              <el-badge :value="chatStore.unreadCount" :max="99" v-if="chatStore.unreadCount > 0">
                <span class="unread-text">未读消息</span>
              </el-badge>
            </div>

            <div class="session-list">
              <div
                v-for="session in chatStore.chatSessions"
                :key="session.repair.id"
                :class="['session-item', { active: currentSession?.repair?.id === session.repair.id }]"
                @click="selectSession(session)"
              >
                <div class="session-avatar">
                  <el-avatar :size="40">
                    {{ session.otherUser.name.charAt(0) }}
                  </el-avatar>
                </div>
                <div class="session-info">
                  <div class="session-title">
                    <span class="user-name">{{ session.otherUser.name }}</span>
                    <span class="user-role">维修工</span>
                  </div>
                  <div class="repair-title">{{ session.repair.title }}</div>
                  <div class="repair-status">
                    <el-tag :type="getStatusType(session.repair.status)" size="small">
                      {{ getStatusText(session.repair.status) }}
                    </el-tag>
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

              <div v-if="chatStore.chatSessions.length === 0" class="empty-state">
                <el-empty description="暂无聊天会话" />
                <p class="empty-tip">当您的报修被分配维修工时，将自动创建对话</p>
              </div>
            </div>
          </div>
        </el-col>

        <!-- 聊天窗口 -->
        <el-col :span="16" class="chat-window-col">
          <div class="chat-window-container">
            <ChatWindow
              :current-session="currentSession"
              v-if="currentSession"
            />
            <div v-else class="no-session">
              <el-empty description="请选择对话开始聊天" :image-size="200" />
              <div class="no-session-tips">
                <h4>使用说明：</h4>
                <ul>
                  <li>选择左侧的对话与维修工沟通</li>
                  <li>您可以询问维修进度、提供更多信息</li>
                  <li>维修工也会通过此渠道联系您</li>
                </ul>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { useUserStore } from '../../stores/user'
import { useChatStore } from '../../stores/chat'
import ChatWindow from '../../components/ChatWindow.vue'

const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()

const currentSession = ref(null)

const currentUser = computed(() => userStore.userInfo)

const loadChatSessions = async () => {
  if (!currentUser.value) return

  try {
    await chatStore.fetchChatSessions(currentUser.value.id)
    console.log('加载到的会话:', chatStore.chatSessions)

    // 如果有会话但未选择，自动选择第一个
    if (chatStore.chatSessions.length > 0 && !currentSession.value) {
      currentSession.value = chatStore.chatSessions[0]
      console.log('自动选择会话:', currentSession.value)
    }
  } catch (error) {
    console.error('加载会话列表失败:', error)
    ElMessage.error('加载会话列表失败')
  }
}

const refreshChat = async () => {
  await loadChatSessions()
  ElMessage.success('已刷新')
}

const selectSession = (session) => {
  console.log('选择会话:', session)
  currentSession.value = session
}

const getLastMessage = (session) => {
  if (!session.messages || session.messages.length === 0) {
    return '暂无消息'
  }
  const lastMessage = session.messages[session.messages.length - 1]
  return lastMessage.content.length > 25
    ? lastMessage.content.substring(0, 25) + '...'
    : lastMessage.content
}

// 状态显示
const getStatusText = (status) => {
  const statusMap = {
    'PENDING': '待审批',
    'APPROVED': '待处理',
    'REJECTED': '已拒绝',
    'IN_PROGRESS': '维修中',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const getStatusType = (status) => {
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

onMounted(() => {
  // 确保用户已登录
  if (!currentUser.value) {
    router.push('/login')
    return
  }

  console.log('用户信息:', currentUser.value)
  loadChatSessions()
})
</script>

<style scoped>
.resident-chat {
  padding: 20px;
  height: calc(100vh - 120px);
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e4e7ed;
}

.chat-header h3 {
  margin: 0;
  color: #303133;
}

.chat-container {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  height: calc(100vh - 180px);
}

.chat-layout {
  height: 100%;
}

/* 会话列表样式 */
.session-list-col {
  border-right: 1px solid #e4e7ed;
  height: 100%;
}

.session-list-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.session-list-header {
  padding: 16px;
  border-bottom: 1px solid #e4e7ed;
  background: #fafafa;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.session-list-header h4 {
  margin: 0;
  color: #303133;
}

.unread-text {
  font-size: 12px;
  color: #909399;
}

.session-list {
  flex: 1;
  overflow-y: auto;
}

.session-item {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  display: flex;
  align-items: flex-start;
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
  flex-shrink: 0;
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
  font-size: 14px;
}

.user-role {
  font-size: 12px;
  color: #67c23a;
  background: #f0f9ff;
  padding: 2px 6px;
  border-radius: 4px;
}

.repair-title {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.repair-status {
  margin-bottom: 6px;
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
  margin-left: 8px;
}

.empty-state {
  padding: 40px 20px;
  text-align: center;
  color: #909399;
}

.empty-tip {
  margin-top: 10px;
  font-size: 12px;
  color: #c0c4cc;
}

/* 聊天窗口样式 */
.chat-window-col {
  height: 100%;
}

.chat-window-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.no-session {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fafafa;
  padding: 40px;
}

.no-session-tips {
  margin-top: 20px;
  text-align: center;
  max-width: 400px;
}

.no-session-tips h4 {
  margin-bottom: 15px;
  color: #606266;
}

.no-session-tips ul {
  text-align: left;
  color: #909399;
  line-height: 1.8;
}

.no-session-tips li {
  margin-bottom: 8px;
}
</style>
