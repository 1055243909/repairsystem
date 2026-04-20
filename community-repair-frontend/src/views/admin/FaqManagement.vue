<template>
  <div class="faq-page">
    <div class="header">
      <h3>常见问题管理</h3>
      <div class="actions">
        <el-button @click="loadFaqs" :loading="loading">刷新</el-button>
        <el-button type="primary" @click="openCreateDialog">新增问题</el-button>
      </div>
    </div>

    <el-table :data="faqs" v-loading="loading" empty-text="暂无常见问题">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="sortOrder" label="排序" width="90" />
      <el-table-column prop="question" label="问题" min-width="260" show-overflow-tooltip />
      <el-table-column prop="answer" label="解决方案" min-width="320" show-overflow-tooltip />
      <el-table-column prop="isActive" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.isActive ? 'success' : 'info'">
            {{ scope.row.isActive ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="updateTime" label="更新时间" width="180">
        <template #default="scope">{{ formatTime(scope.row.updateTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button link :type="scope.row.isActive ? 'warning' : 'success'" @click="toggleActive(scope.row)">
            {{ scope.row.isActive ? '停用' : '启用' }}
          </el-button>
          <el-button link type="danger" @click="deleteFaq(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑常见问题' : '新增常见问题'" width="680px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="问题" prop="question">
          <el-input v-model="form.question" maxlength="300" show-word-limit />
        </el-form-item>
        <el-form-item label="解决方案" prop="answer">
          <el-input v-model="form.answer" type="textarea" :rows="6" maxlength="4000" show-word-limit />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.isActive" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { faqAPI } from '@/api/faq'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const faqs = ref([])
const dialogVisible = ref(false)
const editingId = ref(null)
const formRef = ref()

const form = reactive({ question: '', answer: '', sortOrder: 0, isActive: true })

const rules = {
  question: [{ required: true, message: '请输入问题', trigger: 'blur' }],
  answer: [{ required: true, message: '请输入解决方案', trigger: 'blur' }]
}

const formatTime = (time) => (time ? new Date(time).toLocaleString('zh-CN') : '-')

const loadFaqs = async () => {
  loading.value = true
  try {
    faqs.value = await faqAPI.getAllFaqs()
  } catch (error) {
    console.error('加载FAQ失败:', error)
    ElMessage.error('加载FAQ失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  editingId.value = null
  form.question = ''
  form.answer = ''
  form.sortOrder = 0
  form.isActive = true
  formRef.value?.clearValidate?.()
}

const openCreateDialog = () => {
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  editingId.value = row.id
  form.question = row.question
  form.answer = row.answer
  form.sortOrder = row.sortOrder || 0
  form.isActive = !!row.isActive
  dialogVisible.value = true
}

const submitForm = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (!userStore.userInfo?.id) {
    ElMessage.warning('请先登录')
    return
  }

  saving.value = true
  try {
    const payload = {
      operatorId: userStore.userInfo.id,
      question: form.question,
      answer: form.answer,
      sortOrder: form.sortOrder,
      isActive: form.isActive
    }
    if (editingId.value) {
      await faqAPI.updateFaq(editingId.value, payload)
      ElMessage.success('FAQ已更新')
    } else {
      await faqAPI.createFaq(payload)
      ElMessage.success('FAQ已创建')
    }
    dialogVisible.value = false
    await loadFaqs()
  } catch (error) {
    console.error('保存FAQ失败:', error)
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '保存FAQ失败')
  } finally {
    saving.value = false
  }
}

const toggleActive = async (row) => {
  try {
    await faqAPI.updateFaq(row.id, {
      operatorId: userStore.userInfo?.id,
      isActive: !row.isActive
    })
    ElMessage.success(row.isActive ? '已停用' : '已启用')
    await loadFaqs()
  } catch (error) {
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '更新状态失败')
  }
}

const deleteFaq = async (row) => {
  if (!userStore.userInfo?.id) return
  try {
    await ElMessageBox.confirm('确定删除该常见问题吗？', '提示', { type: 'warning' })
    await faqAPI.deleteFaq(row.id, userStore.userInfo.id)
    ElMessage.success('删除成功')
    await loadFaqs()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '删除失败')
    }
  }
}

onMounted(loadFaqs)
</script>

<style scoped>
.faq-page { padding: 20px; }
.header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.actions { display: flex; gap: 8px; }
</style>

