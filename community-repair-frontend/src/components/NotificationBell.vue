<template>
  <div class="notification-bell">
    <el-popover
      placement="bottom"
      :width="400"
      trigger="click"
      v-model:visible="popoverVisible"
    >
      <template #reference>
        <el-badge :value="unreadCount" :max="99" :hidden="unreadCount === 0">
          <el-button type="text" class="bell-button">
            <el-icon :size="20">
              <Bell />
            </el-icon>
          </el-button>
        </el-badge>
      </template>

      <div class="notification-popover">
        <div class="notification-header">
          <h4>通知中心</h4>
          <div class="header-actions">
            <el-button
              v-if="unreadCount > 0"
              type="text"
              size="small"
              @click="markAllAsRead"
              :loading="markingAll"
            >
              全部已读
            </el-button>
            <el-button
              type="text"
              size="small"
              @click="refreshNotifications"
              :loading="loading"
            >
              <el-icon><Refresh /></el-icon>
            </el-button>
          </div>
        </div>

        <div class="notification-list">
          <div
            v-for="notification in notifications"
            :key="notification.id"
            :class="['notification-item', { unread: notification.status === 'UNREAD' }]"
            @click="handleNotificationClick(notification)"
          >
            <div class="notification-icon">
              <el-icon :color="getNotificationIconColor(notification.type)">
                <component :is="getNotificationIcon(notification.type)" />
              </el-icon>
            </div>
            <div class="notification-content">
              <div class="notification-title">
                {{ notification.title }}
              </div>
              <div class="notification-body">
                {{ notification.content }}
              </div>
              <div class="notification-time">
                {{ formatTime(notification.createTime) }}
              </div>
            </div>
            <div class="notification-actions">
              <el-button
                v-if="notification.status === 'UNREAD'"
                type="text"
                size="small"
                @click.stop="markAsRead(notification.id)"
              >
                标记已读
              </el-button>
            </div>
          </div>

          <div v-if="notifications.length === 0" class="empty-notifications">
            <el-empty description="暂无通知" :image-size="80" />
          </div>
        </div>

        <div class="notification-footer">
          <el-button type="text" @click="goToNotificationPage">查看全部</el-button>
        </div>
      </div>
    </el-popover>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Bell, Refresh, ChatDotRound, Tools, Check, Close, InfoFilled } from '@element-plus/icons-vue'
import { useNotificationStore } from '@/stores/notification'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const notificationStore = useNotificationStore()
const userStore = useUserStore()

const popoverVisible = ref(false)
const loading = ref(false)
const markingAll = ref(false)

const notifications = computed(() => notificationStore.notifications.slice(0, 5)) // 只显示最近5条
const unreadCount = computed(() => notificationStore.unreadCount)

// 获取通知图标
const getNotificationIcon = (type) => {
  const iconMap = {
    'REPAIR_CREATED': InfoFilled,
    'REPAIR_APPROVED': Check,
    'REPAIR_REJECTED': Close,
    'REPAIR_STARTED': Tools,
    'REPAIR_COMPLETED': Check,
    'REPAIR_ASSIGNED': Tools,
    'CHAT_MESSAGE': ChatDotRound,
    'SYSTEM_ANNOUNCEMENT': InfoFilled
  }
  return iconMap[type] || InfoFilled
}

// 获取通知图标颜色
const getNotificationIconColor = (type) => {
  const colorMap = {
    'REPAIR_CREATED': '#409EFF',
    'REPAIR_APPROVED': '#67C23A',
    'REPAIR_REJECTED': '#F56C6C',
    'REPAIR_STARTED': '#E6A23C',
    'REPAIR_COMPLETED': '#67C23A',
    'REPAIR_ASSIGNED': '#409EFF',
    'CHAT_MESSAGE': '#909399',
    'SYSTEM_ANNOUNCEMENT': '#409EFF'
  }
  return colorMap[type] || '#409EFF'
}

// 加载通知
const loadNotifications = async () => {
  if (!userStore.userInfo?.id) return

  loading.value = true
  try {
    await notificationStore.fetchUserNotifications(userStore.userInfo.id)
    await notificationStore.fetchNotificationStats(userStore.userInfo.id)
  } catch (error) {
    console.error('加载通知失败:', error)
  } finally {
    loading.value = false
  }
}

// 刷新通知
const refreshNotifications = async () => {
  await loadNotifications()
  ElMessage.success('通知已刷新')
}

// 标记单个通知为已读
const markAsRead = async (notificationId) => {
  try {
    await notificationStore.markAsRead(notificationId, userStore.userInfo.id)
    ElMessage.success('已标记为已读')
  } catch (error) {
    ElMessage.error('标记失败')
  }
}

// 标记所有通知为已读
const markAllAsRead = async () => {
  markingAll.value = true
  try {
    await notificationStore.markAllAsRead(userStore.userInfo.id)
    ElMessage.success('全部标记为已读')
  } catch (error) {
    ElMessage.error('标记失败')
  } finally {
    markingAll.value = false
  }
}

// 处理通知点击
const handleNotificationClick = (notification) => {
  // 如果是未读通知，先标记为已读
  if (notification.status === 'UNREAD') {
    markAsRead(notification.id)
  }

  // 根据通知类型进行不同的跳转
  switch (notification.type) {
    case 'CHAT_MESSAGE':
      // 跳转到聊天页面
      if (userStore.userInfo?.role === 'RESIDENT') {
        router.push('/resident/chat')
      } else if (userStore.userInfo?.role === 'WORKER') {
        router.push('/worker/chat')
      }
      break
    case 'REPAIR_CREATED':
    case 'REPAIR_APPROVED':
    case 'REPAIR_REJECTED':
    case 'REPAIR_STARTED':
    case 'REPAIR_COMPLETED':
      // 跳转到报修页面
      if (userStore.userInfo?.role === 'RESIDENT') {
        router.push('/resident/dashboard')
      } else if (userStore.userInfo?.role === 'WORKER') {
        router.push('/worker/dashboard')
      }
      break
    default:
      // 默认跳转到通知页面
      goToNotificationPage()
  }

  popoverVisible.value = false
}

// 跳转到通知页面
const goToNotificationPage = () => {
  if (userStore.userInfo?.role === 'RESIDENT') {
    router.push('/resident/notifications')
  } else if (userStore.userInfo?.role === 'WORKER') {
    router.push('/worker/notifications')
  } else {
    router.push('/admin/notifications')
  }
  popoverVisible.value = false
}

// 格式化时间
const formatTime = (timeString) => {
  if (!timeString) return ''
  const date = new Date(timeString)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  // 如果是今天
  if (date.toDateString() === now.toDateString()) {
    return date.toLocaleTimeString('zh-CN', {
      hour: '2-digit',
      minute: '2-digit'
    })
  }

  // 如果是昨天
  const yesterday = new Date(now)
  yesterday.setDate(yesterday.getDate() - 1)
  if (date.toDateString() === yesterday.toDateString()) {
    return '昨天 ' + date.toLocaleTimeString('zh-CN', {
      hour: '2-digit',
      minute: '2-digit'
    })
  }

  // 其他情况显示完整日期
  return date.toLocaleDateString('zh-CN') + ' ' + date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 定时刷新通知
let intervalId = null

onMounted(() => {
  loadNotifications()
  // 每30秒刷新一次通知
  intervalId = setInterval(loadNotifications, 30000)
})

onUnmounted(() => {
  if (intervalId) {
    clearInterval(intervalId)
  }
})
</script>

<style scoped>
.notification-bell {
  display: inline-block;
}

.bell-button {
  padding: 8px;
  color: #606266;
}

.bell-button:hover {
  color: #409EFF;
  background: #ecf5ff;
  border-radius: 4px;
}

.notification-popover {
  max-height: 500px;
  display: flex;
  flex-direction: column;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #e4e7ed;
}

.notification-header h4 {
  margin: 0;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.notification-list {
  flex: 1;
  overflow-y: auto;
  max-height: 350px;
}

.notification-item {
  display: flex;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
  gap: 12px;
}

.notification-item:hover {
  background: #f5f7fa;
}

.notification-item.unread {
  background: #f0f9ff;
}

.notification-item.unread:hover {
  background: #ecf5ff;
}

.notification-icon {
  flex-shrink: 0;
  margin-top: 2px;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-title {
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
  font-size: 14px;
}

.notification-body {
  color: #606266;
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 4px;
  word-wrap: break-word;
}

.notification-time {
  color: #909399;
  font-size: 12px;
}

.notification-actions {
  flex-shrink: 0;
  align-self: center;
}

.empty-notifications {
  padding: 40px 20px;
  text-align: center;
}

.notification-footer {
  padding: 12px 16px;
  border-top: 1px solid #e4e7ed;
  text-align: center;
}

:deep(.el-popover) {
  padding: 0;
}

:deep(.el-badge__content) {
  top: 8px;
  right: 8px;
}
</style>
