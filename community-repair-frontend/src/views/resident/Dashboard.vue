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

    <!-- 用户信息显示 -->
    <div class="user-card">
      <h4>当前用户信息</h4>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户ID">{{ userStore.userInfo?.id || '未获取' }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ userStore.userInfo?.username || '未获取' }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ userStore.userInfo?.name || '未获取' }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ userStore.userInfo?.role || '未获取' }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ userStore.userInfo?.phone || '未获取' }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ userStore.userInfo?.address || '未获取' }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <div class="header">
      <h3>我的报修记录</h3>
      <div class="header-actions">
        <el-button type="primary" @click="showCreateDialog = true">
          <el-icon><Plus /></el-icon>
          新建报修
        </el-button>
        <el-badge :value="unreadCount" :max="99" v-if="unreadCount > 0">
          <el-button type="success" @click="goToChat">
            <el-icon><ChatDotRound /></el-icon>
            消息中心
          </el-button>
        </el-badge>
      </div>
    </div>

    <!-- 报修列表 -->
    <el-table :data="repairs" v-loading="loading" empty-text="暂无报修记录">
      <el-table-column prop="id" label="报修ID" width="100" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="location" label="位置" />
      <el-table-column prop="status" label="状态">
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
      <el-table-column prop="worker" label="维修工" width="120">
        <template #default="scope">
          <span v-if="scope.row.worker">{{ scope.row.worker.name }}</span>
          <span v-else class="no-worker">未分配</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="scope">
          <el-button
            v-if="scope.row.worker"
            type="primary"
            link
            @click="goToRepairChat(scope.row)"
            :disabled="scope.row.status === 'REJECTED' || scope.row.status === 'CANCELLED'"
          >
            <el-icon><ChatDotRound /></el-icon>
            联系维修
          </el-button>
          <span v-else class="no-chat-tip">等待分配</span>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新建报修对话框 -->
    <el-dialog v-model="showCreateDialog" title="新建报修" width="500px" @closed="resetForm">
      <el-form :model="newRepair" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="newRepair.title"
            placeholder="请输入报修标题，如：水管漏水、电路故障等"
            clearable
          />
        </el-form-item>

        <el-form-item label="位置" prop="location">
          <div class="location-input">
            <el-input
              v-model="newRepair.location"
              placeholder="请输入具体报修位置"
              :disabled="useDefaultAddress"
            />
            <div class="location-actions">
              <el-checkbox v-model="useDefaultAddress" @change="handleAddressChange">
                使用我的默认地址
              </el-checkbox>
              <el-button
                v-if="!useDefaultAddress"
                type="text"
                @click="fillDefaultAddress"
                class="fill-address-btn"
              >
                填充默认地址
              </el-button>
            </div>
          </div>
          <div v-if="useDefaultAddress" class="address-tip">
            当前使用默认地址: {{ userStore.userInfo?.address }}
          </div>
        </el-form-item>

        <el-form-item label="详细描述" prop="description">
          <el-input
            v-model="newRepair.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述需要维修的问题，包括：
• 问题的具体表现
• 发生的时间
• 是否影响正常使用
• 其他相关信息"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreateRepair" :loading="creating">
          提交报修
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Bell, Clock, ChatDotRound } from '@element-plus/icons-vue'
import { repairAPI } from '../../api/repair'
import { announcementAPI } from '../../api/announcement'
import { useUserStore } from '../../stores/user'
import { useChatStore } from '../../stores/chat'

const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()

const formRef = ref()
const loading = ref(false)
const creating = ref(false)
const showCreateDialog = ref(false)
const useDefaultAddress = ref(true)
const repairs = ref([])

// 公告相关状态
const announcements = ref([])
const showAllAnnouncements = ref(false)

const newRepair = reactive({
  title: '',
  location: '',
  description: ''
})

const rules = reactive({
  title: [
    { required: true, message: '请输入报修标题', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入报修位置', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入问题描述', trigger: 'blur' },
    { min: 2, message: '描述至少需要 2 个字符', trigger: 'blur' }
  ]
})

// 计算未读消息数
const unreadCount = computed(() => chatStore.unreadCount)

// 加载公告
const loadAnnouncements = async () => {
  try {
    const response = await announcementAPI.getActiveAnnouncements()
    announcements.value = response
  } catch (error) {
    console.error('获取公告失败:', error)
  }
}

// 监听对话框打开，自动填充地址
watch(showCreateDialog, (newVal) => {
  if (newVal) {
    if (useDefaultAddress.value && userStore.userInfo?.address) {
      newRepair.location = userStore.userInfo.address
    }
  }
})

// 处理地址选项变化
const handleAddressChange = (checked) => {
  if (checked && userStore.userInfo?.address) {
    newRepair.location = userStore.userInfo.address
  } else if (!checked) {
    newRepair.location = ''
  }
}

// 手动填充默认地址
const fillDefaultAddress = () => {
  if (userStore.userInfo?.address) {
    newRepair.location = userStore.userInfo.address
    ElMessage.success('已填充默认地址')
  } else {
    ElMessage.warning('未设置默认地址')
  }
}

// 获取报修记录
const loadRepairs = async () => {
  if (!userStore.userInfo?.id) return

  loading.value = true
  try {
    const response = await repairAPI.getRepairsByResident(userStore.userInfo.id)
    repairs.value = response || []
  } catch (error) {
    console.error('获取报修记录失败:', error)
    ElMessage.error('获取报修记录失败')
  } finally {
    loading.value = false
  }
}

// 创建报修
const handleCreateRepair = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate()
  if (!valid) return

  creating.value = true
  try {
    const response = await repairAPI.createRepair(newRepair, userStore.userInfo.id)

    ElMessage.success('报修提交成功！我们会尽快处理')
    showCreateDialog.value = false
    resetForm()
    loadRepairs()
  } catch (error) {
    console.error('提交报修失败:', error)
    ElMessage.error('提交报修失败: ' + (error.response?.data || error.message))
  } finally {
    creating.value = false
  }
}

// 重置表单
const resetForm = () => {
  newRepair.title = ''
  newRepair.description = ''
  if (useDefaultAddress.value && userStore.userInfo?.address) {
    newRepair.location = userStore.userInfo.address
  } else {
    newRepair.location = ''
  }
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

// 跳转到聊天页面
const goToChat = () => {
  router.push('/resident/chat')
}

// 跳转到特定报修的聊天
const goToRepairChat = (repair) => {
  if (repair.worker) {
    router.push('/resident/chat')
    // 这里可以传递参数，在聊天页面自动选择对应的会话
    ElMessage.info(`即将与维修工 ${repair.worker.name} 沟通`)
  }
}

// 状态显示
const getStatusText = (status) => {
  const statusMap = {
    'PENDING': '待审批',
    'APPROVED': '已批准',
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

/* 头部样式 */
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  margin-top: 20px;
}

.header h3 {
  margin: 0;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.user-card {
  margin-bottom: 20px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
}

.user-card h4 {
  margin-bottom: 10px;
  color: #606266;
}

.location-input {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.location-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 5px;
}

.fill-address-btn {
  padding: 0;
  height: auto;
}

.address-tip {
  margin-top: 5px;
  padding: 8px 12px;
  background: #f0f9ff;
  border: 1px solid #91d5ff;
  border-radius: 4px;
  color: #1890ff;
  font-size: 12px;
}

.no-worker {
  color: #909399;
  font-style: italic;
}

.no-chat-tip {
  color: #c0c4cc;
  font-size: 12px;
}

:deep(.el-table .el-button--primary.is-link) {
  padding: 4px 8px;
  font-size: 12px;
}
</style>
