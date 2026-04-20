<template>
  <div class="layout-container">
    <el-container>
      <el-header>
        <div class="header-content">
          <h2>维修工工作台</h2>
          <div class="user-info">
            <!-- 添加通知铃铛 -->
            <NotificationBell />
            <el-badge :value="chatUnreadCount" :max="99" v-if="chatUnreadCount > 0" class="message-badge">
              <el-icon><ChatDotRound /></el-icon>
            </el-badge>
            <span>欢迎，{{ userStore.userInfo?.name || '维修工' }}</span>
            <el-button type="primary" @click="handleLogout">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu router>
            <el-menu-item index="/worker/dashboard">
              <el-icon><Tools /></el-icon>
              <span>维修任务</span>
            </el-menu-item>
            <el-menu-item index="/worker/chat">
              <el-icon><ChatDotRound /></el-icon>
              <span>消息中心</span>
              <el-badge v-if="chatUnreadCount > 0" :value="chatUnreadCount" :max="99" class="menu-badge" />
            </el-menu-item>
            <!-- 添加通知菜单 -->
            <el-menu-item index="/worker/notifications">
              <el-icon><Bell /></el-icon>
              <span>通知中心</span>
              <el-badge v-if="notificationUnreadCount > 0" :value="notificationUnreadCount" :max="99" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="/worker/forum">
              <el-icon><Reading /></el-icon>
              <span>社区论坛</span>
            </el-menu-item>
            <el-menu-item index="/worker/faq">
              <el-icon><QuestionFilled /></el-icon>
              <span>常见问题</span>
            </el-menu-item>
            <el-menu-item index="/worker/profile">
              <el-icon><User /></el-icon>
              <span>个人信息</span>
            </el-menu-item>
            <el-menu-item index="/worker/assistant">
              <el-icon><ChatDotRound /></el-icon>
              <span>AI助手</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Tools, ChatDotRound, Bell, Reading, User, QuestionFilled } from '@element-plus/icons-vue'
import { useUserStore } from '../../stores/user'
import { useChatStore } from '../../stores/chat'
import { useNotificationStore } from '../../stores/notification'
import NotificationBell from '../../components/NotificationBell.vue'

const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()
const notificationStore = useNotificationStore()

const chatUnreadCount = ref(0)
const notificationUnreadCount = ref(0)
let chatIntervalId = null
let notificationIntervalId = null

// 计算属性，用于显示未读数量
const totalUnreadCount = computed(() => {
  return chatUnreadCount.value + notificationUnreadCount.value
})

// 加载聊天未读消息数
const loadChatUnreadCount = async () => {
  if (userStore.userInfo) {
    try {
      await chatStore.fetchUnreadCount(userStore.userInfo.id)
      chatUnreadCount.value = chatStore.unreadCount
    } catch (error) {
      console.error('加载未读消息数失败:', error)
    }
  }
}

// 加载通知未读数
const loadNotificationUnreadCount = async () => {
  if (userStore.userInfo) {
    try {
      await notificationStore.fetchNotificationStats(userStore.userInfo.id)
      notificationUnreadCount.value = notificationStore.unreadCount
    } catch (error) {
      console.error('加载通知未读数失败:', error)
    }
  }
}

// 加载所有未读数
const loadAllUnreadCounts = async () => {
  await Promise.all([
    loadChatUnreadCount(),
    loadNotificationUnreadCount()
  ])
}

onMounted(() => {
  loadAllUnreadCounts()
  // 每30秒刷新一次未读消息数
  chatIntervalId = setInterval(loadChatUnreadCount, 30000)
  // 每30秒刷新一次通知未读数
  notificationIntervalId = setInterval(loadNotificationUnreadCount, 30000)
})

onUnmounted(() => {
  if (chatIntervalId) {
    clearInterval(chatIntervalId)
  }
  if (notificationIntervalId) {
    clearInterval(notificationIntervalId)
  }
})

const handleLogout = () => {
  userStore.clearUserInfo()
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.message-badge {
  margin-right: 8px;
}

.menu-badge {
  margin-left: 8px;
}

:deep(.el-menu-item) {
  position: relative;
  display: flex;
  align-items: center;
}

:deep(.el-badge) {
  margin-left: auto;
}
</style>
