<template>
  <div class="forum-page">
    <div class="forum-header">
      <div>
        <h3>{{ pageTitle }}</h3>
        <p class="forum-subtitle">{{ pageSubtitle }}</p>
      </div>
      <div class="forum-actions">
        <div v-if="isAdmin" class="review-switch">
          <span>发帖需审核</span>
          <el-switch
            v-model="reviewEnabled"
            :loading="settingLoading"
            inline-prompt
            active-text="开启"
            inactive-text="关闭"
            @change="handleReviewSwitchChange"
          />
        </div>
        <el-input
          v-model="keyword"
          placeholder="搜索标题/内容"
          clearable
          style="width: 260px"
          @keyup.enter="handleSearch"
        />
        <el-button @click="handleSearch" :loading="loading">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="loadPosts" :loading="loading">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
        <el-button v-if="!isAdmin" type="primary" @click="showCreateDialog">
          <el-icon><Plus /></el-icon>
          发布帖子
        </el-button>
      </div>
    </div>

    <el-alert
      v-if="!isAdmin"
      title="居民和维修工可以在这里发帖交流，点击帖子可进入详情页查看评论、点赞和收藏。"
      type="info"
      :closable="false"
      class="forum-tip"
    />

    <el-table :data="posts" v-loading="loading" empty-text="暂无帖子" @row-dblclick="openDetail">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
        <template #default="scope">
          <el-button link type="primary" @click="openDetail(scope.row)">{{ scope.row.title }}</el-button>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="内容" min-width="240" show-overflow-tooltip />
      <el-table-column prop="author.name" label="作者" width="120">
        <template #default="scope">
          <div>
            <div>{{ scope.row.author?.name || '未知用户' }}</div>
            <small class="author-role">{{ getRoleText(scope.row.author?.role) }}</small>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="reviewStatus" label="审核" width="100">
        <template #default="scope">
          <el-tag :type="getReviewTagType(scope.row.reviewStatus)">{{ getReviewText(scope.row.reviewStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="pinned" label="置顶" width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.pinned" type="warning">置顶</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column v-if="isAdmin" prop="visible" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.visible ? 'success' : 'info'">
            {{ scope.row.visible ? '可见' : '隐藏' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="likeCount" label="点赞" width="90" />
      <el-table-column prop="favoriteCount" label="收藏" width="90" />
      <el-table-column prop="commentCount" label="评论" width="90" />
      <el-table-column prop="updateTime" label="更新时间" width="180">
        <template #default="scope">{{ formatTime(scope.row.updateTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" :width="isAdmin ? 360 : 240" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="openDetail(scope.row)">详情</el-button>
          <el-button link type="primary" @click="openEditDialog(scope.row)" :disabled="!canEditPost(scope.row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(scope.row)" :disabled="!canEditPost(scope.row)">删除</el-button>
          <template v-if="isAdmin">
            <el-button link type="warning" @click="handleTogglePinned(scope.row)">
              {{ scope.row.pinned ? '取消置顶' : '置顶' }}
            </el-button>
            <el-button link type="info" @click="handleToggleVisible(scope.row)">
              {{ scope.row.visible ? '隐藏' : '显示' }}
            </el-button>
            <el-button
              v-if="scope.row.reviewStatus === 'PENDING'"
              link
              type="success"
              @click="handleReview(scope.row, 'APPROVED')"
            >
              通过
            </el-button>
            <el-button
              v-if="scope.row.reviewStatus === 'PENDING'"
              link
              type="danger"
              @click="handleReview(scope.row, 'REJECTED')"
            >
              拒绝
            </el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-bar">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :page-sizes="[5, 10, 20]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @current-change="loadPosts"
        @size-change="handleSizeChange"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @closed="resetForm">
      <el-form ref="formRef" :model="postForm" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="postForm.title" placeholder="请输入帖子标题" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="postForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入帖子内容"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { forumAPI } from '@/api/forum'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const posts = ref([])
const dialogVisible = ref(false)
const editingId = ref(null)
const formRef = ref()
const keyword = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)
const reviewEnabled = ref(true)
const settingLoading = ref(false)

const postForm = reactive({
  title: '',
  content: ''
})

const rules = reactive({
  title: [
    { required: true, message: '请输入帖子标题', trigger: 'blur' },
    { min: 2, max: 200, message: '标题长度在 2 到 200 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入帖子内容', trigger: 'blur' },
    { min: 2, message: '内容至少需要 2 个字符', trigger: 'blur' }
  ]
})

const isAdmin = computed(() => userStore.userInfo?.role === 'ADMIN' || route.path.startsWith('/admin'))
const currentUserId = computed(() => userStore.userInfo?.id)

const pageTitle = computed(() => (isAdmin.value ? '论坛管理' : '社区论坛'))
const pageSubtitle = computed(() =>
  isAdmin.value ? '管理员可进行审核、置顶、隐藏和编辑管理' : '居民和维修工可以发布、评论、点赞和收藏帖子'
)

const loadPosts = async () => {
  loading.value = true
  try {
    const params = { keyword: keyword.value, page: page.value, size: size.value }
    if (currentUserId.value) {
      params.userId = currentUserId.value
    }
    const response = isAdmin.value ? await forumAPI.getAllPosts(params) : await forumAPI.getPublicPosts(params)
    posts.value = response?.items || []
    total.value = response?.total || 0
  } catch (error) {
    console.error('获取帖子失败:', error)
    const status = error?.response?.status
    const message = typeof error?.response?.data === 'string' ? error.response.data : null
    ElMessage.error(message || (status ? `获取帖子失败(${status})` : '获取帖子失败'))
  } finally {
    loading.value = false
  }
}

const loadReviewSetting = async () => {
  if (!isAdmin.value) return
  settingLoading.value = true
  try {
    const response = await forumAPI.getReviewSetting()
    reviewEnabled.value = response?.reviewEnabled !== false
  } catch (error) {
    console.error('获取论坛审核开关失败:', error)
    ElMessage.error('获取审核开关失败')
  } finally {
    settingLoading.value = false
  }
}

const handleReviewSwitchChange = async (value) => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录')
    return
  }
  settingLoading.value = true
  try {
    const response = await forumAPI.updateReviewSetting({
      operatorId: currentUserId.value,
      reviewEnabled: value
    })
    reviewEnabled.value = response?.reviewEnabled !== false
    ElMessage.success(value ? '已开启发帖审核' : '已关闭发帖审核')
  } catch (error) {
    reviewEnabled.value = !value
    console.error('更新论坛审核开关失败:', error)
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '更新审核开关失败')
  } finally {
    settingLoading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  loadPosts()
}

const handleSizeChange = () => {
  page.value = 1
  loadPosts()
}

const openDetail = (row) => {
  router.push({ path: `${route.path}/${row.id}` })
}

const showCreateDialog = () => {
  editingId.value = null
  postForm.title = ''
  postForm.content = ''
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  if (!canEditPost(row)) {
    ElMessage.warning('无权编辑该帖子')
    return
  }
  editingId.value = row.id
  postForm.title = row.title
  postForm.content = row.content
  dialogVisible.value = true
}

const resetForm = () => {
  editingId.value = null
  postForm.title = ''
  postForm.content = ''
  formRef.value?.clearValidate?.()
}

const handleSubmit = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    if (editingId.value) {
      await forumAPI.updatePost(editingId.value, {
        title: postForm.title,
        content: postForm.content,
        operatorId: currentUserId.value
      })
      ElMessage.success('帖子已更新')
    } else {
      await forumAPI.createPost({
        title: postForm.title,
        content: postForm.content,
        authorId: currentUserId.value
      })
      ElMessage.success('帖子已发布')
    }
    dialogVisible.value = false
    await loadPosts()
  } catch (error) {
    console.error('保存帖子失败:', error)
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '保存帖子失败')
  } finally {
    saving.value = false
  }
}

const handleDelete = async (row) => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    await ElMessageBox.confirm('确定要删除这篇帖子吗？', '提示', { type: 'warning' })
    await forumAPI.deletePost(row.id, currentUserId.value)
    ElMessage.success('帖子已删除')
    await loadPosts()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除帖子失败:', error)
      ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '删除帖子失败')
    }
  }
}

const handleTogglePinned = async (row) => {
  if (!currentUserId.value) return
  try {
    await forumAPI.togglePinned(row.id, {
      operatorId: currentUserId.value,
      pinned: !row.pinned
    })
    ElMessage.success(row.pinned ? '已取消置顶' : '已置顶')
    await loadPosts()
  } catch (error) {
    console.error('修改置顶状态失败:', error)
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '修改置顶状态失败')
  }
}

const handleToggleVisible = async (row) => {
  if (!currentUserId.value) return
  try {
    await forumAPI.toggleVisible(row.id, {
      operatorId: currentUserId.value,
      visible: !row.visible
    })
    ElMessage.success(row.visible ? '已隐藏帖子' : '已显示帖子')
    await loadPosts()
  } catch (error) {
    console.error('修改显示状态失败:', error)
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '修改显示状态失败')
  }
}

const handleReview = async (row, reviewStatus) => {
  if (!currentUserId.value) return
  try {
    await forumAPI.reviewPost(row.id, {
      operatorId: currentUserId.value,
      reviewStatus,
      reviewRemark: reviewStatus === 'APPROVED' ? '管理员已通过审核' : '管理员已拒绝该帖子'
    })
    ElMessage.success(reviewStatus === 'APPROVED' ? '审核已通过' : '审核已拒绝')
    await loadPosts()
  } catch (error) {
    console.error('审核失败:', error)
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '审核失败')
  }
}

const canEditPost = (row) => {
  if (isAdmin.value) return true
  return row?.author?.id && currentUserId.value && row.author.id === currentUserId.value
}

const getRoleText = (role) => {
  const roleMap = { RESIDENT: '居民', WORKER: '维修工', ADMIN: '管理员' }
  return roleMap[role] || '未知'
}

const getReviewText = (status) => {
  const map = { PENDING: '待审', APPROVED: '已通过', REJECTED: '已拒绝' }
  return map[status] || '未知'
}

const getReviewTagType = (status) => {
  const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const dialogTitle = computed(() => (editingId.value ? '编辑帖子' : '发布帖子'))

onMounted(() => {
  if (!userStore.userInfo) {
    userStore.loadUserInfo()
  }
  if (!userStore.userInfo) {
    router.push('/login')
    return
  }
  loadReviewSetting()
  loadPosts()
})
</script>

<style scoped>
.forum-page { padding: 20px; }
.forum-header {
  display: flex; justify-content: space-between; align-items: flex-start; gap: 16px; margin-bottom: 16px;
}
.forum-header h3 { margin: 0 0 8px; }
.forum-subtitle { margin: 0; color: #909399; }
.forum-actions { display: flex; gap: 12px; flex-wrap: wrap; justify-content: flex-end; }
.review-switch { display: flex; align-items: center; gap: 8px; color: #606266; }
.forum-tip { margin-bottom: 16px; }
.author-role { color: #909399; }
.pagination-bar { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>



