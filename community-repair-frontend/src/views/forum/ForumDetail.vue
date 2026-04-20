<template>
  <div class="forum-detail-page" v-loading="loading">
    <div class="detail-toolbar">
      <el-button @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
      <div class="detail-toolbar-actions">
        <el-button :type="post?.likedByCurrentUser ? 'danger' : 'primary'" @click="handleLike">
          <el-icon><Pointer /></el-icon>
          {{ post?.likedByCurrentUser ? '取消点赞' : '点赞' }} ({{ post?.likeCount || 0 }})
        </el-button>
        <el-button :type="post?.favoritedByCurrentUser ? 'warning' : 'success'" @click="handleFavorite">
          <el-icon><Star /></el-icon>
          {{ post?.favoritedByCurrentUser ? '取消收藏' : '收藏' }} ({{ post?.favoriteCount || 0 }})
        </el-button>
        <template v-if="isAdmin && post?.reviewStatus === 'PENDING'">
          <el-button type="success" @click="handleReview('APPROVED')">通过审核</el-button>
          <el-button type="danger" @click="handleReview('REJECTED')">拒绝审核</el-button>
        </template>
      </div>
    </div>

    <el-card class="post-card" v-if="post">
      <template #header>
        <div class="post-header">
          <div>
            <h2>{{ post.title }}</h2>
            <div class="post-meta">
              <el-tag :type="getReviewTagType(post.reviewStatus)">{{ getReviewText(post.reviewStatus) }}</el-tag>
              <el-tag v-if="post.pinned" type="warning">置顶</el-tag>
              <span>作者：{{ post.author?.name || '未知' }}</span>
              <span>更新时间：{{ formatTime(post.updateTime) }}</span>
            </div>
          </div>
        </div>
      </template>

      <div class="post-content">{{ post.content }}</div>

      <div class="post-footer">
        <span>点赞 {{ post.likeCount || 0 }}</span>
        <span>收藏 {{ post.favoriteCount || 0 }}</span>
        <span>评论 {{ post.commentCount || 0 }}</span>
      </div>
    </el-card>

    <el-card class="comment-card" v-if="post">
      <template #header>
        <div class="comment-header">
          <h3>评论与回复</h3>
          <div v-if="replyTarget" class="reply-tip">
            正在回复：{{ replyTarget.author?.name || '未知用户' }}
            <el-button link type="danger" @click="replyTarget = null">取消回复</el-button>
          </div>
        </div>
      </template>

      <el-form ref="commentFormRef" :model="commentForm" :rules="rules" label-width="0px">
        <el-form-item prop="content">
          <el-input
            v-model="commentForm.content"
            type="textarea"
            :rows="4"
            :placeholder="replyTarget ? '写下你的回复...' : '写下你的评论...'
            "
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
        <div class="comment-actions">
          <el-button type="primary" :loading="commenting" @click="submitComment">
            {{ replyTarget ? '发表回复' : '发表评论' }}
          </el-button>
        </div>
      </el-form>

      <el-empty v-if="comments.length === 0" description="暂无评论，快来抢沙发吧" />

      <div class="comment-list" v-else>
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-main">
            <div class="comment-meta">
              <strong>{{ comment.author?.name || '未知用户' }}</strong>
              <span>{{ formatTime(comment.createTime) }}</span>
              <el-tag size="small" type="info" v-if="comment.parentCommentId">回复</el-tag>
            </div>
            <div class="comment-content">{{ comment.content }}</div>
            <div class="comment-actions-inline">
              <el-button link type="primary" @click="prepareReply(comment)">回复</el-button>
            </div>
          </div>

          <div v-if="comment.replies?.length" class="reply-list">
            <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
              <div class="comment-meta">
                <strong>{{ reply.author?.name || '未知用户' }}</strong>
                <span>回复 {{ comment.author?.name || '未知用户' }}</span>
                <span>{{ formatTime(reply.createTime) }}</span>
              </div>
              <div class="comment-content">{{ reply.content }}</div>
              <div class="comment-actions-inline">
                <el-button link type="primary" @click="prepareReply(reply)">继续回复</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Pointer, Star } from '@element-plus/icons-vue'
import { forumAPI } from '@/api/forum'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const commenting = ref(false)
const post = ref(null)
const comments = ref([])
const replyTarget = ref(null)
const commentFormRef = ref()

const commentForm = reactive({
  content: ''
})

const rules = reactive({
  content: [
    { required: true, message: '请输入评论内容', trigger: 'blur' },
    { min: 2, message: '评论至少需要 2 个字符', trigger: 'blur' }
  ]
})

const isAdmin = computed(() => route.path.startsWith('/admin'))
const currentUserId = computed(() => userStore.userInfo?.id)
const postId = computed(() => route.params.id)
const listPath = computed(() => route.path.replace(/\/\d+$/, ''))

const loadDetail = async () => {
  loading.value = true
  try {
    const response = await forumAPI.getPostById(postId.value, currentUserId.value)
    post.value = response?.post || null
    comments.value = response?.comments || []
  } catch (error) {
    console.error('加载帖子详情失败:', error)
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '加载帖子详情失败')
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push(listPath.value)
}

const prepareReply = (comment) => {
  replyTarget.value = comment
  commentForm.content = ''
}

const submitComment = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  const valid = await commentFormRef.value?.validate().catch(() => false)
  if (!valid) return

  commenting.value = true
  try {
    await forumAPI.addComment(postId.value, {
      authorId: currentUserId.value,
      operatorId: currentUserId.value,
      content: commentForm.content,
      parentCommentId: replyTarget.value?.id || null
    })
    ElMessage.success(replyTarget.value ? '回复已发表' : '评论已发表')
    commentForm.content = ''
    replyTarget.value = null
    await loadDetail()
  } catch (error) {
    console.error('发表评论失败:', error)
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '发表评论失败')
  } finally {
    commenting.value = false
  }
}

const handleLike = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    const response = await forumAPI.toggleLike(postId.value, currentUserId.value)
    post.value = response
    ElMessage.success(response.likedByCurrentUser ? '已点赞' : '已取消点赞')
  } catch (error) {
    console.error('点赞失败:', error)
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '点赞失败')
  }
}

const handleFavorite = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    const response = await forumAPI.toggleFavorite(postId.value, currentUserId.value)
    post.value = response
    ElMessage.success(response.favoritedByCurrentUser ? '已收藏' : '已取消收藏')
  } catch (error) {
    console.error('收藏失败:', error)
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '收藏失败')
  }
}

const handleReview = async (reviewStatus) => {
  if (!currentUserId.value) return
  try {
    await forumAPI.reviewPost(postId.value, {
      operatorId: currentUserId.value,
      reviewStatus,
      reviewRemark: reviewStatus === 'APPROVED' ? '管理员已通过审核' : '管理员已拒绝该帖子'
    })
    await loadDetail()
    ElMessage.success(reviewStatus === 'APPROVED' ? '审核通过' : '审核拒绝')
  } catch (error) {
    console.error('审核失败:', error)
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '审核失败')
  }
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

onMounted(() => {
  if (!userStore.userInfo) {
    router.push('/login')
    return
  }
  loadDetail()
})
</script>

<style scoped>
.forum-detail-page { padding: 20px; }
.detail-toolbar {
  display: flex; justify-content: space-between; gap: 16px; margin-bottom: 16px; flex-wrap: wrap;
}
.detail-toolbar-actions { display: flex; gap: 12px; flex-wrap: wrap; }
.post-card, .comment-card { margin-bottom: 16px; }
.post-header h2 { margin: 0 0 12px; }
.post-meta {
  display: flex; gap: 10px; flex-wrap: wrap; align-items: center; color: #606266; font-size: 14px;
}
.post-content { white-space: pre-wrap; line-height: 1.8; font-size: 15px; }
.post-footer { display: flex; gap: 20px; margin-top: 16px; color: #909399; }
.comment-header { display: flex; justify-content: space-between; align-items: center; gap: 12px; }
.reply-tip { color: #909399; }
.comment-actions { display: flex; justify-content: flex-end; margin-top: 8px; }
.comment-list { margin-top: 20px; }
.comment-item {
  padding: 14px 0; border-top: 1px solid #ebeef5;
}
.comment-main { margin-bottom: 10px; }
.comment-meta {
  display: flex; gap: 10px; align-items: center; flex-wrap: wrap; color: #909399; margin-bottom: 6px;
}
.comment-content { white-space: pre-wrap; line-height: 1.7; }
.reply-list {
  margin-left: 24px; padding-left: 12px; border-left: 2px solid #ebeef5;
}
.reply-item { margin-top: 12px; padding-top: 12px; border-top: 1px dashed #ebeef5; }
.comment-actions-inline { margin-top: 4px; }
</style>


