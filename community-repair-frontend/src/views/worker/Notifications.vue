<template>
  <div class="notifications-page">
    <div class="page-header">
      <h2>通知中心</h2>
      <div class="header-actions">
        <el-button
            v-if="notificationStore.unreadCount > 0"
            type="primary"
            @click="markAllAsRead"
            :loading="markingAll"
        >
          全部标记为已读
        </el-button>
        <el-button
            type="default"
            @click="refreshNotifications"
            :loading="loading"
        >
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
        <el-button
            v-if="hasReadNotifications"
            type="danger"
            @click="clearReadNotifications"
        >
          清空已读
        </el-button>
      </div>
    </div>

    <div class="stats-card">
      <el-card>
        <div class="stats-content">
          <div class="stat-item">
            <div class="stat-label">总通知数</div>
            <div class="stat-value">{{ notificationStore.totalCount }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">未读通知</div>
            <div class="stat-value unread">{{ notificationStore.unreadCount }}</div>
          </div>
        </div>
      </el-card>
    </div>

    <div class="notifications-container">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>通知列表</span>
            <el-radio-group v-model="filterStatus" @change="loadNotifications">
              <el-radio-button label="">全部</el-radio-button>
              <el-radio-button label="UNREAD">未读</el-radio-button>
              <el-radio-button label="READ">已读</el-radio-button>
            </el-radio-group>
          </div>
        </template>

        <div class="notifications-list">
          <div
              v-for="notification in notificationStore.notifications"
              :key="notification.id"
              :class="['notification-card', { unread: notification.status === 'UNREAD' }]"
          >
            <div class="notification-header">
              <div class="notification-title-section">
                <el-icon :color="getNotificationIconColor(notification.type)" class="notification-icon">
                  <component :is="getNotificationIcon(notification.type)" />
                </el-icon>
                <span class="notification-title">{{ notification.title }}</span>
                <el-tag
                    :type="getNotificationTagType(notification.type)"
                    size="small"
                >
                  {{ getNotificationTypeText(notification.type) }}
                </el-tag>
              </div>
              <div class="notification-actions">
                <el-button
                    v-if="notification.status === 'UNREAD'"
                    type="text"
                    size="small"
                    @click="markAsRead(notification.id)"
                >
                  标记已读
                </el-button>
                <el-button
                    type="text"
                    size="small"
                    @click="deleteNotification(notification.id)"
                >
                  删除
                </el-button>
              </div>
            </div>

            <div class="notification-content">
              {{ notification.content }}
            </div>

            <div class="notification-footer">
              <span class="notification-time">
                {{ formatTime(notification.createTime) }}
              </span>
              <span class="notification-status" :class="notification.status.toLowerCase()">
                {{ notification.status === 'UNREAD' ? '未读' : '已读' }}
              </span>
            </div>
          </div>

          <div v-if="notificationStore.notifications.length === 0" class="empty-state">
            <el-empty description="暂无通知" :image-size="120" />
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, ChatDotRound, Tools, Check, Close, InfoFilled } from '@element-plus/icons-vue'
import { useNotificationStore } from '@/stores/notification'
import { useUserStore } from '@/stores/user'

const notificationStore = useNotificationStore()
const userStore = useUserStore()

const loading = ref(false)
const markingAll = ref(false)
const filterStatus = ref('')

const hasReadNotifications = computed(() => {
  return notificationStore.notifications.some(n => n.status === 'READ')
})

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

// 获取通知标签类型
const getNotificationTagType = (type) => {
  const typeMap = {
    'REPAIR_CREATED': 'info',
    'REPAIR_APPROVED': 'success',
    'REPAIR_REJECTED': 'danger',
    'REPAIR_STARTED': 'warning',
    'REPAIR_COMPLETED': 'success',
    'REPAIR_ASSIGNED': 'primary',
    'CHAT_MESSAGE': 'info',
    'SYSTEM_ANNOUNCEMENT': 'info'
  }
  return typeMap[type] || 'info'
}

// 获取通知类型文本
const getNotificationTypeText = (type) => {
  const textMap = {
    'REPAIR_CREATED': '报修创建',
    'REPAIR_APPROVED': '审批通过',
    'REPAIR_REJECTED': '审批拒绝',
    'REPAIR_STARTED': '开始维修',
    'REPAIR_COMPLETED': '维修完成',
    'REPAIR_ASSIGNED': '任务分配',
    'CHAT_MESSAGE': '新消息',
    'SYSTEM_ANNOUNCEMENT': '系统公告'
  }
  return textMap[type] || '通知'
}

// 加载通知
const loadNotifications = async () => {
  if (!userStore.userInfo?.id) return

  loading.value = true
  try {
    await notificationStore.fetchUserNotifications(userStore.userInfo.id)
    await notificationStore.fetchNotificationStats(userStore.userInfo.id)

    // 应用筛选
    if (filterStatus.value) {
      notificationStore.notifications = notificationStore.notifications.filter(
          n => n.status === filterStatus.value
      )
    }
  } catch (error) {
    console.error('加载通知失败:', error)
    ElMessage.error('加载通知失败')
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

// 删除通知
const deleteNotification = async (notificationId) => {
  try {
    await ElMessageBox.confirm('确定要删除这条通知吗？', '删除确认', {
      type: 'warning'
    })

    await notificationStore.deleteNotification(notificationId, userStore.userInfo.id)
    ElMessage.success('通知已删除')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 清空已读通知
const clearReadNotifications = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有已读通知吗？此操作不可恢复。', '清空确认', {
      type: 'warning'
    })

    await notificationStore.clearReadNotifications(userStore.userInfo.id)
    ElMessage.success('已读通知已清空')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清空失败')
    }
  }
}

// 格式化时间
const formatTime = (timeString) => {
  if (!timeString) return ''
  const date = new Date(timeString)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadNotifications()
})
</script>

<style scoped>
.notifications-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.stats-card {
  margin-bottom: 20px;
}

.stats-content {
  display: flex;
  gap: 40px;
}

.stat-item {
  text-align: center;
}

.stat-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-value.unread {
  color: #f56c6c;
}

.notifications-container {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notifications-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.notification-card {
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  transition: all 0.3s;
}

.notification-card.unread {
  border-left: 4px solid #409EFF;
  background: #f0f9ff;
}

.notification-card:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.notification-title-section {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.notification-icon {
  flex-shrink: 0;
}

.notification-title {
  font-weight: 600;
  color: #303133;
  font-size: 16px;
}

.notification-actions {
  flex-shrink: 0;
}

.notification-content {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 12px;
  padding-left: 24px;
}

.notification-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-left: 24px;
}

.notification-time {
  color: #909399;
  font-size: 12px;
}

.notification-status {
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
}

.notification-status.unread {
  background: #f56c6c;
  color: white;
}

.notification-status.read {
  background: #67c23a;
  color: white;
}

.empty-state {
  padding: 40px 0;
  text-align: center;
}
</style>
