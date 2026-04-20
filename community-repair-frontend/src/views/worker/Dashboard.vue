<template>
  <div class="dashboard">
    <!-- 公告区域 -->
    <div class="announcements-section" v-if="announcements.length > 0">
      <el-card class="announcements-card">
        <template #header>
          <div class="announcements-header">
            <span class="announcements-title">
              <el-icon><Bell /></el-icon>
              社区公告
            </span>
            <el-button
              v-if="announcements.length > 1"
              type="text"
              @click="showAllAnnouncements = !showAllAnnouncements"
            >
              {{ showAllAnnouncements ? '收起' : `展开全部 (${announcements.length})` }}
            </el-button>
          </div>
        </template>

        <div class="announcements-content">
          <!-- 显示最新公告 -->
          <div class="latest-announcement" v-if="announcements[0]">
            <h4>{{ announcements[0].title }}</h4>
            <p class="announcement-content">{{ announcements[0].content }}</p>
            <div class="announcement-meta">
              <span class="update-time">
                <el-icon><Clock /></el-icon>
                更新时间：{{ formatTime(announcements[0].updateTime) }}
              </span>
            </div>
          </div>

          <!-- 显示其他公告（可折叠） -->
          <el-collapse-transition>
            <div v-show="showAllAnnouncements" class="other-announcements">
              <el-divider />
              <div
                v-for="(announcement, index) in announcements.slice(1)"
                :key="announcement.id"
                class="announcement-item"
              >
                <h5>{{ announcement.title }}</h5>
                <p class="announcement-content">{{ announcement.content }}</p>
                <div class="announcement-meta">
                  <span class="update-time">
                    <el-icon><Clock /></el-icon>
                    更新时间：{{ formatTime(announcement.updateTime) }}
                  </span>
                </div>
                <el-divider v-if="index < announcements.slice(1).length - 1" />
              </div>
            </div>
          </el-collapse-transition>
        </div>
      </el-card>
    </div>

    <!-- 欢迎信息 -->
    <div class="welcome-card">
      <el-card>
        <div class="welcome-content">
          <div class="welcome-text">
            <h3>欢迎，{{ userStore.userInfo?.name }}！</h3>
            <p>这里是您的工作台，可以查看和更新您的维修任务</p>
          </div>
          <div class="stats-overview">
            <el-statistic title="待处理" :value="stats.pending" />
            <el-statistic title="进行中" :value="stats.inProgress" />
            <el-statistic title="已完成" :value="stats.completed" />
            <el-badge :value="unreadCount" :max="99" v-if="unreadCount > 0">
              <el-statistic title="未读消息" :value="unreadCount" />
            </el-badge>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 维修任务列表 -->
    <div class="repair-list">
      <div class="list-header">
        <h3>我的维修任务</h3>
        <div class="filter-actions">
          <el-select v-model="filterStatus" placeholder="筛选状态" @change="loadRepairs">
            <el-option label="全部" value="" />
            <el-option label="待处理" value="APPROVED" />
            <el-option label="维修中" value="IN_PROGRESS" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
          <el-button @click="loadRepairs" :loading="loading">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
          <el-badge :value="unreadCount" :max="99" v-if="unreadCount > 0">
            <el-button type="success" @click="goToChat">
              <el-icon><ChatDotRound /></el-icon>
              消息中心
            </el-button>
          </el-badge>
        </div>
      </div>

      <el-table :data="repairs" v-loading="loading" empty-text="暂无维修任务">
        <el-table-column prop="id" label="报修ID" width="80" />
        <el-table-column prop="title" label="标题" width="150" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="location" label="位置" width="120" />
        <el-table-column prop="resident.name" label="报修人" width="100" />
        <el-table-column prop="resident.phone" label="联系电话" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.updateTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 'APPROVED'"
              type="primary"
              size="small"
              @click="showStartDialog(scope.row)"
            >
              开始维修
            </el-button>
            <el-button
              v-if="scope.row.status === 'IN_PROGRESS'"
              type="success"
              size="small"
              @click="showCompleteDialog(scope.row)"
            >
              完成维修
            </el-button>
            <el-button
              v-if="scope.row.status !== 'APPROVED' && scope.row.status !== 'IN_PROGRESS'"
              type="info"
              size="small"
              @click="showDetailDialog(scope.row)"
            >
              查看详情
            </el-button>
            <el-button
              v-if="scope.row.resident"
              type="warning"
              size="small"
              @click="goToRepairChat(scope.row)"
              :disabled="!canChat(scope.row.status)"
            >
              <el-icon><ChatDotRound /></el-icon>
              联系居民
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 开始维修对话框 -->
    <el-dialog v-model="showStartDialogVisible" title="开始维修" width="500px">
      <el-form label-width="80px">
        <el-form-item label="报修信息">
          <div class="repair-info">
            <p><strong>标题：</strong>{{ currentRepair?.title }}</p>
            <p><strong>位置：</strong>{{ currentRepair?.location }}</p>
            <p><strong>描述：</strong>{{ currentRepair?.description }}</p>
            <p><strong>报修人：</strong>{{ currentRepair?.resident?.name }}</p>
            <p><strong>联系电话：</strong>{{ currentRepair?.resident?.phone }}</p>
            <p><strong>管理员备注：</strong>{{ currentRepair?.adminRemark || '无' }}</p>
          </div>
        </el-form-item>

        <el-form-item label="提示">
          <div class="action-tip">
            <el-alert title="确认开始维修后，任务状态将更新为'维修中'" type="info" :closable="false" />
            <p class="chat-tip">开始维修后，您可以通过消息中心与居民沟通</p>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showStartDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStartRepair" :loading="processing">
          确认开始维修
        </el-button>
      </template>
    </el-dialog>

    <!-- 完成维修对话框 -->
    <el-dialog v-model="showCompleteDialogVisible" title="完成维修" width="500px">
      <el-form :model="completeForm" label-width="80px">
        <el-form-item label="报修信息">
          <div class="repair-info">
            <p><strong>标题：</strong>{{ currentRepair?.title }}</p>
            <p><strong>位置：</strong>{{ currentRepair?.location }}</p>
            <p><strong>描述：</strong>{{ currentRepair?.description }}</p>
            <p><strong>报修人：</strong>{{ currentRepair?.resident?.name }}</p>
          </div>
        </el-form-item>

        <el-form-item label="维修备注" prop="remark" required>
          <el-input
            v-model="completeForm.remark"
            type="textarea"
            :rows="4"
            placeholder="请填写维修情况说明，例如：
• 维修的具体内容
• 更换的零件
• 测试结果
• 其他需要说明的情况"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showCompleteDialogVisible = false">取消</el-button>
        <el-button
          type="success"
          @click="handleCompleteRepair"
          :loading="processing"
          :disabled="!completeForm.remark"
        >
          确认完成
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="showDetailDialogVisible" title="维修详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="报修ID">{{ currentRepair?.id }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentRepair?.status)">
            {{ getStatusText(currentRepair?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="标题">{{ currentRepair?.title }}</el-descriptions-item>
        <el-descriptions-item label="位置">{{ currentRepair?.location }}</el-descriptions-item>
        <el-descriptions-item label="报修人" :span="2">{{ currentRepair?.resident?.name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentRepair?.resident?.phone }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatTime(currentRepair?.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="2">
          {{ currentRepair?.description }}
        </el-descriptions-item>
        <el-descriptions-item label="管理员备注" v-if="currentRepair?.adminRemark">
          {{ currentRepair.adminRemark }}
        </el-descriptions-item>
        <el-descriptions-item label="维修备注" v-if="currentRepair?.workerRemark">
          {{ currentRepair.workerRemark }}
        </el-descriptions-item>
        <el-descriptions-item label="最后更新时间" :span="2">
          {{ formatTime(currentRepair?.updateTime) }}
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="showDetailDialogVisible = false">关闭</el-button>
        <el-button
          v-if="currentRepair?.resident && canChat(currentRepair?.status)"
          type="primary"
          @click="goToCurrentRepairChat"
        >
          联系居民
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh, Bell, Clock, ChatDotRound } from '@element-plus/icons-vue'
import { workerAPI } from '../../api/worker'
import { announcementAPI } from '../../api/announcement'
import { useUserStore } from '../../stores/user'
import { useChatStore } from '../../stores/chat'

const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()

const loading = ref(false)
const processing = ref(false)
const filterStatus = ref('')
const repairs = ref([])

// 公告相关状态
const announcements = ref([])
const showAllAnnouncements = ref(false)

const stats = reactive({
  pending: 0,
  inProgress: 0,
  completed: 0
})

// 对话框相关
const showStartDialogVisible = ref(false)
const showCompleteDialogVisible = ref(false)
const showDetailDialogVisible = ref(false)
const currentRepair = ref(null)

const completeForm = reactive({
  remark: ''
})

// 计算未读消息数
const unreadCount = computed(() => chatStore.unreadCount)

// 检查是否可以聊天
const canChat = (status) => {
  return status === 'APPROVED' || status === 'IN_PROGRESS' || status === 'COMPLETED'
}

// 加载公告
const loadAnnouncements = async () => {
  try {
    const response = await announcementAPI.getActiveAnnouncements()
    announcements.value = response
  } catch (error) {
    console.error('获取公告失败:', error)
  }
}

// 加载维修任务
const loadRepairs = async () => {
  if (!userStore.userInfo?.id) return

  loading.value = true
  try {
    const response = await workerAPI.getRepairsByWorker(userStore.userInfo.id)

    // 应用状态筛选
    if (filterStatus.value) {
      repairs.value = response.filter(repair => repair.status === filterStatus.value)
    } else {
      repairs.value = response
    }

    // 更新统计信息
    updateStats(response)
  } catch (error) {
    console.error('获取维修任务失败:', error)
    ElMessage.error('获取维修任务失败')
  } finally {
    loading.value = false
  }
}

// 更新统计信息
const updateStats = (repairsList) => {
  stats.pending = repairsList.filter(r => r.status === 'APPROVED').length
  stats.inProgress = repairsList.filter(r => r.status === 'IN_PROGRESS').length
  stats.completed = repairsList.filter(r => r.status === 'COMPLETED').length
}

// 显示开始维修对话框
const showStartDialog = (repair) => {
  currentRepair.value = repair
  showStartDialogVisible.value = true
}

// 显示完成维修对话框
const showCompleteDialog = (repair) => {
  currentRepair.value = repair
  completeForm.remark = ''
  showCompleteDialogVisible.value = true
}

// 显示详情对话框
const showDetailDialog = (repair) => {
  currentRepair.value = repair
  showDetailDialogVisible.value = true
}

// 处理开始维修
const handleStartRepair = async () => {
  processing.value = true
  try {
    const response = await workerAPI.startRepair(currentRepair.value.id, userStore.userInfo.id)

    ElMessage.success(response.message || '已开始维修')
    showStartDialogVisible.value = false
    // 重新加载数据获取最新状态
    await loadRepairs()
  } catch (error) {
    console.error('开始维修失败:', error)
    // 即使有错误也重新加载数据，因为可能操作已经成功
    await loadRepairs()
    ElMessage.error('开始维修操作可能已完成，请刷新页面确认')
  } finally {
    processing.value = false
  }
}

// 处理完成维修
const handleCompleteRepair = async () => {
  if (!completeForm.remark) {
    ElMessage.warning('请填写维修备注')
    return
  }

  processing.value = true
  try {
    const response = await workerAPI.completeRepair(
      currentRepair.value.id,
      userStore.userInfo.id,
      completeForm.remark
    )

    ElMessage.success(response.message || '维修完成！')
    showCompleteDialogVisible.value = false
    // 重新加载数据获取最新状态
    await loadRepairs()
  } catch (error) {
    console.error('完成维修失败:', error)
    // 即使有错误也重新加载数据，因为可能操作已经成功
    await loadRepairs()
    ElMessage.error('完成维修操作可能已完成，请刷新页面确认')
  } finally {
    processing.value = false
  }
}

// 跳转到聊天页面
const goToChat = () => {
  router.push('/worker/chat')
}

// 跳转到特定报修的聊天
const goToRepairChat = (repair) => {
  if (repair.resident && canChat(repair.status)) {
    router.push('/worker/chat')
    ElMessage.info(`即将与居民 ${repair.resident.name} 沟通`)
  } else {
    ElMessage.warning('当前状态无法联系居民')
  }
}

// 从详情对话框跳转到聊天
const goToCurrentRepairChat = () => {
  if (currentRepair.value?.resident && canChat(currentRepair.value.status)) {
    router.push('/worker/chat')
    ElMessage.info(`即将与居民 ${currentRepair.value.resident.name} 沟通`)
  }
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

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadRepairs()
  loadAnnouncements()
  // 加载未读消息数
  if (userStore.userInfo?.id) {
    chatStore.fetchUnreadCount(userStore.userInfo.id)
  }
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

/* 公告区域样式 */
.announcements-section {
  margin-bottom: 20px;
}

.announcements-card {
  border-left: 4px solid #409eff;
}

.announcements-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.announcements-title {
  font-weight: bold;
  color: #409eff;
  display: flex;
  align-items: center;
  gap: 8px;
}

.announcements-content {
  max-height: 400px;
  overflow-y: auto;
}

.latest-announcement h4 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 16px;
}

.announcement-item h5 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 14px;
}

.announcement-content {
  margin: 0 0 10px 0;
  color: #606266;
  line-height: 1.6;
  white-space: pre-wrap;
}

.announcement-meta {
  display: flex;
  justify-content: flex-end;
}

.update-time {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
}

.other-announcements {
  margin-top: 10px;
}

/* 原有样式保持不变 */
.welcome-card {
  margin-bottom: 20px;
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-text h3 {
  margin: 0 0 8px 0;
  color: #303133;
}

.welcome-text p {
  margin: 0;
  color: #606266;
}

.stats-overview {
  display: flex;
  gap: 30px;
  align-items: center;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.list-header h3 {
  margin: 0;
  color: #303133;
}

.filter-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.repair-info {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 4px;
  font-size: 14px;
}

.repair-info p {
  margin: 5px 0;
}

.action-tip {
  margin-top: 10px;
}

.chat-tip {
  margin-top: 8px;
  padding: 8px 12px;
  background: #f0f9ff;
  border: 1px solid #91d5ff;
  border-radius: 4px;
  color: #1890ff;
  font-size: 12px;
}

:deep(.el-table .el-button) {
  margin: 2px;
}

:deep(.el-table .el-button--warning) {
  background: #e6a23c;
  border-color: #e6a23c;
}

:deep(.el-table .el-button--warning:hover) {
  background: #d4882c;
  border-color: #d4882c;
}
</style>
