<template>
  <div class="dashboard">
    <!-- 统计信息 -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :span="4">
          <el-statistic title="待审批" :value="stats.pending" />
        </el-col>
        <el-col :span="4">
          <el-statistic title="已批准" :value="stats.approved" />
        </el-col>
        <el-col :span="4">
          <el-statistic title="维修中" :value="stats.inProgress" />
        </el-col>
        <el-col :span="4">
          <el-statistic title="已完成" :value="stats.completed" />
        </el-col>
        <el-col :span="4">
          <el-statistic title="已拒绝" :value="stats.rejected" />
        </el-col>
        <el-col :span="4">
          <el-statistic title="总计" :value="stats.total" />
        </el-col>
      </el-row>
    </div>

    <!-- 标签页切换 -->
    <div class="tabs-section">
      <el-tabs v-model="activeTab" type="card">
        <el-tab-pane label="报修管理" name="repairs">
          <!-- 报修列表内容 -->
          <div class="repair-list">
            <div class="list-header">
              <h3>报修管理</h3>
              <div class="filter-actions">
                <el-select v-model="filterStatus" placeholder="筛选状态" @change="loadRepairs">
                  <el-option label="全部" value="" />
                  <el-option label="待审批" value="PENDING" />
                  <el-option label="已批准" value="APPROVED" />
                  <el-option label="维修中" value="IN_PROGRESS" />
                  <el-option label="已完成" value="COMPLETED" />
                  <el-option label="已拒绝" value="REJECTED" />
                </el-select>
                <el-button @click="loadRepairs" :loading="loading">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
                <el-button
                  type="danger"
                  @click="handleBatchDelete"
                  :disabled="selectedRepairs.length === 0"
                >
                  <el-icon><Delete /></el-icon>
                  批量删除 ({{ selectedRepairs.length }})
                </el-button>
              </div>
            </div>

            <el-table
              :data="repairs"
              v-loading="loading"
              empty-text="暂无报修记录"
              @selection-change="handleSelectionChange"
            >
              <el-table-column type="selection" width="55" />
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
              <el-table-column prop="worker.name" label="维修工" width="100">
                <template #default="scope">
                  {{ scope.row.worker?.name || '未分配' }}
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="提交时间" width="180">
                <template #default="scope">
                  {{ formatTime(scope.row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="250" fixed="right">
                <template #default="scope">
                  <el-button
                    v-if="scope.row.status === 'PENDING'"
                    type="success"
                    size="small"
                    @click="showApproveDialog(scope.row)"
                  >
                    批准
                  </el-button>
                  <el-button
                    v-if="scope.row.status === 'PENDING'"
                    type="danger"
                    size="small"
                    @click="showRejectDialog(scope.row)"
                  >
                    拒绝
                  </el-button>
                  <el-button
                    v-if="scope.row.status !== 'PENDING'"
                    type="info"
                    size="small"
                    @click="showDetailDialog(scope.row)"
                  >
                    详情
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    @click="handleDeleteRepair(scope.row)"
                    class="delete-btn"
                  >
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="公告管理" name="announcements">
          <!-- 公告管理内容 -->
          <div class="announcement-management">
            <div class="list-header">
              <h3>公告管理</h3>
              <div class="management-actions">
                <el-button type="primary" @click="showCreateAnnouncementDialog">
                  <el-icon><Plus /></el-icon>
                  新建公告
                </el-button>
                <el-button @click="loadAnnouncements" :loading="announcementLoading">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </div>
            </div>

            <el-table :data="announcements" v-loading="announcementLoading" empty-text="暂无公告">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="title" label="标题" />
              <el-table-column prop="content" label="内容" show-overflow-tooltip />
              <el-table-column prop="updateTime" label="更新时间" width="180">
                <template #default="scope">
                  {{ formatTime(scope.row.updateTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="isActive" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.isActive ? 'success' : 'info'">
                    {{ scope.row.isActive ? '已发布' : '已关闭' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="showEditAnnouncementDialog(scope.row)">
                    编辑
                  </el-button>
                  <el-button
                    v-if="scope.row.isActive"
                    type="warning"
                    size="small"
                    @click="toggleAnnouncementStatus(scope.row, false)"
                  >
                    关闭
                  </el-button>
                  <el-button
                    v-else
                    type="success"
                    size="small"
                    @click="toggleAnnouncementStatus(scope.row, true)"
                  >
                    发布
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    @click="handleDeleteAnnouncement(scope.row.id)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="用户管理" name="users">
          <!-- 用户管理 -->
          <div class="user-management">
            <div class="list-header">
              <h3>用户管理</h3>
              <div class="management-actions">
                <el-button type="primary" @click="showCreateUserDialog">
                  <el-icon><Plus /></el-icon>
                  新建用户
                </el-button>
                <el-select v-model="userFilterRole" placeholder="筛选角色" @change="loadUsers" style="width: 120px">
                  <el-option label="全部" value="" />
                  <el-option label="居民" value="RESIDENT" />
                  <el-option label="维修工" value="WORKER" />
                  <el-option label="管理员" value="ADMIN" />
                </el-select>
                <el-button @click="loadUsers" :loading="userLoading">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </div>
            </div>

            <el-table :data="users" v-loading="userLoading" empty-text="暂无用户">
              <el-table-column prop="id" label="用户ID" width="80" />
              <el-table-column prop="username" label="用户名" width="120" />
              <el-table-column prop="name" label="姓名" width="100" />
              <el-table-column prop="phone" label="电话" width="130" />
              <el-table-column prop="address" label="地址" show-overflow-tooltip />
              <el-table-column prop="role" label="角色" width="100">
                <template #default="scope">
                  <el-tag :type="getRoleType(scope.row.role)">
                    {{ getRoleText(scope.row.role) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="showEditUserDialog(scope.row)">
                    编辑
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    @click="handleDeleteUser(scope.row)"
                    :disabled="scope.row.id === userStore.userInfo?.id"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 报修相关对话框 -->
    <el-dialog v-model="showApproveDialogVisible" title="批准报修" width="500px">
      <el-form :model="approveForm" label-width="80px">
        <el-form-item label="报修信息">
          <div class="repair-info">
            <p><strong>标题：</strong>{{ currentRepair?.title }}</p>
            <p><strong>位置：</strong>{{ currentRepair?.location }}</p>
            <p><strong>描述：</strong>{{ currentRepair?.description }}</p>
            <p><strong>报修人：</strong>{{ currentRepair?.resident?.name }} ({{ currentRepair?.resident?.phone }})</p>
          </div>
        </el-form-item>

        <el-form-item label="分配维修工" prop="workerId" required>
          <el-select v-model="approveForm.workerId" placeholder="请选择维修工" style="width: 100%">
            <el-option
              v-for="worker in workers"
              :key="worker.id"
              :label="`${worker.name} (${worker.phone})`"
              :value="worker.id"
            />
          </el-select>
          <div class="worker-info" v-if="selectedWorker">
            <p><strong>当前选择：</strong>{{ selectedWorker.name }}</p>
            <p><strong>电话：</strong>{{ selectedWorker.phone }}</p>
          </div>
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="approveForm.remark"
            type="textarea"
            :rows="3"
            placeholder="可填写审批备注信息（可选）"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showApproveDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          @click="handleApprove"
          :loading="processing"
          :disabled="!approveForm.workerId"
        >
          确认批准
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showRejectDialogVisible" title="拒绝报修" width="500px">
      <el-form :model="rejectForm" label-width="80px">
        <el-form-item label="报修信息">
          <div class="repair-info">
            <p><strong>标题：</strong>{{ currentRepair?.title }}</p>
            <p><strong>位置：</strong>{{ currentRepair?.location }}</p>
            <p><strong>描述：</strong>{{ currentRepair?.description }}</p>
          </div>
        </el-form-item>

        <el-form-item label="拒绝原因" prop="remark" required>
          <el-input
            v-model="rejectForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请填写拒绝原因"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showRejectDialogVisible = false">取消</el-button>
        <el-button
          type="danger"
          @click="handleReject"
          :loading="processing"
          :disabled="!rejectForm.remark"
        >
          确认拒绝
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDetailDialogVisible" title="报修详情" width="600px">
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
        <el-descriptions-item label="维修工" v-if="currentRepair?.worker">
          {{ currentRepair.worker.name }} ({{ currentRepair.worker.phone }})
        </el-descriptions-item>
        <el-descriptions-item label="管理员备注" v-if="currentRepair?.adminRemark">
          {{ currentRepair.adminRemark }}
        </el-descriptions-item>
        <el-descriptions-item label="维修备注" v-if="currentRepair?.workerRemark">
          {{ currentRepair.workerRemark }}
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="showDetailDialogVisible = false">关闭</el-button>
        <el-button
          type="danger"
          @click="handleDeleteRepair(currentRepair)"
        >
          删除此报修
        </el-button>
      </template>
    </el-dialog>

    <!-- 公告相关对话框 -->
    <el-dialog v-model="showCreateAnnouncementDialogVisible" title="新建公告" width="600px">
      <el-form :model="newAnnouncement" :rules="announcementRules" ref="createAnnouncementFormRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="newAnnouncement.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="newAnnouncement.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showCreateAnnouncementDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreateAnnouncement" :loading="announcementProcessing">
          发布公告
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showEditAnnouncementDialogVisible" title="编辑公告" width="600px">
      <el-form :model="editAnnouncement" :rules="announcementRules" ref="editAnnouncementFormRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="editAnnouncement.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="editAnnouncement.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch
            v-model="editAnnouncement.isActive"
            active-text="发布"
            inactive-text="关闭"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showEditAnnouncementDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpdateAnnouncement" :loading="announcementProcessing">
          更新公告
        </el-button>
      </template>
    </el-dialog>

    <!-- 用户管理对话框 -->
    <el-dialog v-model="showCreateUserDialogVisible" :title="isEditingUser ? '编辑用户' : '新建用户'" width="500px">
      <el-form :model="userForm" :rules="userRules" ref="userFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password" :rules="isEditingUser ? [] : userRules.password">
          <el-input
            v-model="userForm.password"
            type="password"
            placeholder="请输入密码"
            :placeholder="isEditingUser ? '留空表示不修改密码' : '请输入密码'"
          />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="userForm.name" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="userForm.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="居民" value="RESIDENT" />
            <el-option label="维修工" value="WORKER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showCreateUserDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveUser" :loading="userProcessing">
          {{ isEditingUser ? '更新用户' : '创建用户' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Plus, Delete } from '@element-plus/icons-vue'
import { adminAPI } from '../../api/admin'
import { announcementAPI } from '../../api/announcement'
import { userManagementAPI } from '../../api/userManagement'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()

// 标签页状态
const activeTab = ref('repairs')

// 报修相关状态
const loading = ref(false)
const processing = ref(false)
const filterStatus = ref('')
const repairs = ref([])
const workers = ref([])
const selectedRepairs = ref([]) // 选中的报修记录
const stats = reactive({
  pending: 0,
  approved: 0,
  inProgress: 0,
  completed: 0,
  rejected: 0,
  total: 0
})

// 公告相关状态
const announcementLoading = ref(false)
const announcementProcessing = ref(false)
const announcements = ref([])

// 用户管理相关状态
const userLoading = ref(false)
const userProcessing = ref(false)
const users = ref([])
const userFilterRole = ref('')

// 对话框状态
const showApproveDialogVisible = ref(false)
const showRejectDialogVisible = ref(false)
const showDetailDialogVisible = ref(false)
const showCreateAnnouncementDialogVisible = ref(false)
const showEditAnnouncementDialogVisible = ref(false)
const showCreateUserDialogVisible = ref(false)

const currentRepair = ref(null)
const currentAnnouncement = ref(null)
const currentUser = ref(null)
const isEditingUser = ref(false)

// 表单数据
const approveForm = reactive({
  workerId: '',
  remark: ''
})

const rejectForm = reactive({
  remark: ''
})

const newAnnouncement = reactive({
  title: '',
  content: ''
})

const editAnnouncement = reactive({
  id: null,
  title: '',
  content: '',
  isActive: true
})

const userForm = reactive({
  username: '',
  password: '',
  name: '',
  phone: '',
  address: '',
  role: ''
})

// 计算选中的维修工信息
const selectedWorker = computed(() => {
  return workers.value.find(worker => worker.id === approveForm.workerId) || null
})

// 表单验证规则
const announcementRules = reactive({
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' },
    { min: 5, message: '内容至少需要 5 个字符', trigger: 'blur' }
  ]
})

const userRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少需要 6 个字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
})

// 表单引用
const createAnnouncementFormRef = ref()
const editAnnouncementFormRef = ref()
const userFormRef = ref()

// 报修相关方法
const loadRepairs = async () => {
  loading.value = true
  try {
    let response
    if (filterStatus.value) {
      response = await adminAPI.getAllRepairs()
      repairs.value = response.filter(repair => repair.status === filterStatus.value)
    } else {
      response = await adminAPI.getAllRepairs()
      repairs.value = response
    }
  } catch (error) {
    console.error('获取报修记录失败:', error)
    ElMessage.error('获取报修记录失败')
  } finally {
    loading.value = false
  }
}

const loadWorkers = async () => {
  try {
    // 从用户管理中获取所有维修工
    const allUsers = await userManagementAPI.getAllUsers()
    workers.value = allUsers.filter(user => user.role === 'WORKER')

    if (workers.value.length === 0) {
      ElMessage.warning('系统中暂无维修工，请先创建维修工用户')
    }
  } catch (error) {
    console.error('获取维修工列表失败:', error)
    ElMessage.error('获取维修工列表失败')
  }
}

const loadStats = async () => {
  try {
    const response = await adminAPI.getRepairStats()
    Object.assign(stats, response)
    stats.total = stats.pending + stats.approved + stats.inProgress + stats.completed + stats.rejected
  } catch (error) {
    console.error('获取统计信息失败:', error)
  }
}

// 选择报修记录
const handleSelectionChange = (selection) => {
  selectedRepairs.value = selection
}

// 删除单个报修记录
const handleDeleteRepair = async (repair) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除报修记录 "${repair.title}" 吗？此操作不可恢复。`,
      '删除确认',
      {
        type: 'warning',
        confirmButtonText: '确定删除',
        cancelButtonText: '取消'
      }
    )

    processing.value = true
    try {
      await adminAPI.deleteRepair(repair.id)
      ElMessage.success('报修记录删除成功')

      // 关闭详情对话框（如果打开的话）
      if (showDetailDialogVisible.value) {
        showDetailDialogVisible.value = false
      }

      // 重新加载数据
      await loadRepairs()
      await loadStats()
    } catch (error) {
      console.error('删除报修记录失败:', error)
      ElMessage.error('删除报修记录失败: ' + (error.response?.data || error.message))
    } finally {
      processing.value = false
    }
  } catch (error) {
    // 用户取消删除
    if (error !== 'cancel') {
      console.error('删除操作异常:', error)
    }
  }
}

// 批量删除报修记录
const handleBatchDelete = async () => {
  if (selectedRepairs.value.length === 0) {
    ElMessage.warning('请选择要删除的报修记录')
    return
  }

  try {
    const repairTitles = selectedRepairs.value.map(repair => repair.title).join('、')
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedRepairs.value.length} 条报修记录吗？\n包含：${repairTitles}`,
      '批量删除确认',
      {
        type: 'warning',
        confirmButtonText: '确定删除',
        cancelButtonText: '取消'
      }
    )

    processing.value = true
    try {
      // 逐个删除选中的报修记录
      for (const repair of selectedRepairs.value) {
        await adminAPI.deleteRepair(repair.id)
      }

      ElMessage.success(`成功删除 ${selectedRepairs.value.length} 条报修记录`)

      // 清空选择
      selectedRepairs.value = []

      // 重新加载数据
      await loadRepairs()
      await loadStats()
    } catch (error) {
      console.error('批量删除报修记录失败:', error)
      ElMessage.error('批量删除报修记录失败: ' + (error.response?.data || error.message))
    } finally {
      processing.value = false
    }
  } catch (error) {
    // 用户取消删除
    if (error !== 'cancel') {
      console.error('批量删除操作异常:', error)
    }
  }
}

// 公告相关方法
const loadAnnouncements = async () => {
  announcementLoading.value = true
  try {
    const response = await announcementAPI.getAllAnnouncements()
    announcements.value = response
  } catch (error) {
    console.error('获取公告列表失败:', error)
    ElMessage.error('获取公告列表失败')
  } finally {
    announcementLoading.value = false
  }
}

const showCreateAnnouncementDialog = () => {
  newAnnouncement.title = ''
  newAnnouncement.content = ''
  showCreateAnnouncementDialogVisible.value = true
}

const showEditAnnouncementDialog = (announcement) => {
  currentAnnouncement.value = announcement
  editAnnouncement.id = announcement.id
  editAnnouncement.title = announcement.title
  editAnnouncement.content = announcement.content
  editAnnouncement.isActive = announcement.isActive
  showEditAnnouncementDialogVisible.value = true
}

const handleCreateAnnouncement = async () => {
  if (!createAnnouncementFormRef.value) return

  const valid = await createAnnouncementFormRef.value.validate()
  if (!valid) return

  announcementProcessing.value = true
  try {
    await announcementAPI.createAnnouncement(newAnnouncement)
    ElMessage.success('公告创建成功')
    showCreateAnnouncementDialogVisible.value = false
    loadAnnouncements()
  } catch (error) {
    console.error('创建公告失败:', error)
    ElMessage.error('创建公告失败: ' + (error.response?.data || error.message))
  } finally {
    announcementProcessing.value = false
  }
}

const handleUpdateAnnouncement = async () => {
  if (!editAnnouncementFormRef.value) return

  const valid = await editAnnouncementFormRef.value.validate()
  if (!valid) return

  announcementProcessing.value = true
  try {
    await announcementAPI.updateAnnouncement(editAnnouncement.id, editAnnouncement)
    ElMessage.success('公告更新成功')
    showEditAnnouncementDialogVisible.value = false
    loadAnnouncements()
  } catch (error) {
    console.error('更新公告失败:', error)
    ElMessage.error('更新公告失败: ' + (error.response?.data || error.message))
  } finally {
    announcementProcessing.value = false
  }
}

const toggleAnnouncementStatus = async (announcement, isActive) => {
  try {
    await announcementAPI.updateAnnouncement(announcement.id, {
      title: announcement.title,
      content: announcement.content,
      isActive: isActive
    })
    ElMessage.success(isActive ? '公告已发布' : '公告已关闭')
    loadAnnouncements()
  } catch (error) {
    console.error('更新公告状态失败:', error)
    ElMessage.error('更新公告状态失败')
  }
}

const handleDeleteAnnouncement = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个公告吗？', '删除确认', {
      type: 'warning'
    })

    await announcementAPI.deleteAnnouncement(id)
    ElMessage.success('公告删除成功')
    loadAnnouncements()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除公告失败:', error)
      ElMessage.error('删除公告失败')
    }
  }
}

// 用户管理相关方法
const loadUsers = async () => {
  userLoading.value = true
  try {
    let response
    if (userFilterRole.value) {
      response = await userManagementAPI.getUsersByRole(userFilterRole.value)
    } else {
      response = await userManagementAPI.getAllUsers()
    }
    users.value = response
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败')
  } finally {
    userLoading.value = false
  }
}

const showCreateUserDialog = () => {
  isEditingUser.value = false
  resetUserForm()
  showCreateUserDialogVisible.value = true
}

const showEditUserDialog = (user) => {
  isEditingUser.value = true
  currentUser.value = user
  userForm.username = user.username
  userForm.password = '' // 密码留空，表示不修改
  userForm.name = user.name
  userForm.phone = user.phone
  userForm.address = user.address
  userForm.role = user.role
  showCreateUserDialogVisible.value = true
}

const resetUserForm = () => {
  userForm.username = ''
  userForm.password = ''
  userForm.name = ''
  userForm.phone = ''
  userForm.address = ''
  userForm.role = ''
  if (userFormRef.value) {
    userFormRef.value.clearValidate()
  }
}

const handleSaveUser = async () => {
  if (!userFormRef.value) return

  const valid = await userFormRef.value.validate()
  if (!valid) return

  userProcessing.value = true
  try {
    if (isEditingUser.value) {
      await userManagementAPI.updateUser(currentUser.value.id, userForm)
      ElMessage.success('用户更新成功')
      // 如果更新的是维修工，重新加载维修工列表
      if (userForm.role === 'WORKER') {
        await loadWorkers()
      }
    } else {
      await userManagementAPI.createUser(userForm)
      ElMessage.success('用户创建成功')
      // 如果创建的是维修工，重新加载维修工列表
      if (userForm.role === 'WORKER') {
        await loadWorkers()
      }
    }
    showCreateUserDialogVisible.value = false
    loadUsers()
  } catch (error) {
    console.error('保存用户失败:', error)
    ElMessage.error('保存用户失败: ' + (error.response?.data || error.message))
  } finally {
    userProcessing.value = false
  }
}

const handleDeleteUser = async (user) => {
  // 禁止删除自己
  if (user.id === userStore.userInfo?.id) {
    ElMessage.warning('不能删除当前登录的用户')
    return
  }

  try {
    await ElMessageBox.confirm(`确定要删除用户 "${user.name}" 吗？此操作不可恢复。`, '删除确认', {
      type: 'warning'
    })

    await userManagementAPI.deleteUser(user.id)
    ElMessage.success('用户删除成功')
    // 如果删除的是维修工，重新加载维修工列表
    if (user.role === 'WORKER') {
      await loadWorkers()
    }
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除用户失败:', error)
      ElMessage.error('删除用户失败')
    }
  }
}

// 报修操作方法
const showApproveDialog = async (repair) => {
  currentRepair.value = repair
  approveForm.workerId = ''
  approveForm.remark = ''

  // 确保维修工列表已加载
  if (workers.value.length === 0) {
    await loadWorkers()
  }

  showApproveDialogVisible.value = true
}

const showRejectDialog = (repair) => {
  currentRepair.value = repair
  rejectForm.remark = ''
  showRejectDialogVisible.value = true
}

const showDetailDialog = (repair) => {
  currentRepair.value = repair
  showDetailDialogVisible.value = true
}

const handleApprove = async () => {
  if (!approveForm.workerId) {
    ElMessage.warning('请选择维修工')
    return
  }

  processing.value = true
  try {
    await adminAPI.approveRepair(
      currentRepair.value.id,
      approveForm.workerId,
      approveForm.remark || '已批准'
    )

    ElMessage.success('报修已批准')
    showApproveDialogVisible.value = false
    loadRepairs()
    loadStats()
  } catch (error) {
    console.error('批准报修失败:', error)
    ElMessage.error('批准报修失败: ' + (error.response?.data || error.message))
  } finally {
    processing.value = false
  }
}

const handleReject = async () => {
  if (!rejectForm.remark) {
    ElMessage.warning('请填写拒绝原因')
    return
  }

  processing.value = true
  try {
    await adminAPI.rejectRepair(currentRepair.value.id, rejectForm.remark)

    ElMessage.success('报修已拒绝')
    showRejectDialogVisible.value = false
    loadRepairs()
    loadStats()
  } catch (error) {
    console.error('拒绝报修失败:', error)
    ElMessage.error('拒绝报修失败: ' + (error.response?.data || error.message))
  } finally {
    processing.value = false
  }
}

// 工具方法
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

const getRoleText = (role) => {
  const roleMap = {
    'RESIDENT': '居民',
    'WORKER': '维修工',
    'ADMIN': '管理员'
  }
  return roleMap[role] || role
}

const getRoleType = (role) => {
  const typeMap = {
    'RESIDENT': '',
    'WORKER': 'warning',
    'ADMIN': 'danger'
  }
  return typeMap[role] || ''
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadRepairs()
  loadWorkers()
  loadStats()
  loadAnnouncements()
  loadUsers()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stats-cards {
  margin-bottom: 20px;
}

.tabs-section {
  margin-top: 20px;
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

.filter-actions,
.management-actions {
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

.worker-info {
  margin-top: 10px;
  padding: 10px;
  background: #f0f9ff;
  border: 1px solid #91d5ff;
  border-radius: 4px;
  font-size: 12px;
}

.worker-info p {
  margin: 2px 0;
}

.announcement-management,
.user-management {
  margin-top: 10px;
}

.delete-btn {
  margin-left: 8px;
}

:deep(.el-table .el-button--danger) {
  background: #f56c6c;
  border-color: #f56c6c;
}

:deep(.el-table .el-button--danger:hover) {
  background: #e54545;
  border-color: #e54545;
}
</style>
