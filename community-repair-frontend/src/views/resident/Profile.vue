<template>
  <div class="profile-page">
    <el-card>
      <template #header>
        <div class="header">
          <span>个人信息管理</span>
          <el-button @click="loadProfile" :loading="loading">刷新</el-button>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" class="profile-form">
        <el-form-item label="用户名">
          <el-input :model-value="userStore.userInfo?.username" disabled />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="form.password" type="password" placeholder="留空表示不修改" show-password />
        </el-form-item>
      </el-form>

      <div class="actions">
        <el-button type="primary" :loading="saving" @click="saveProfile">保存修改</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { profileAPI } from '@/api/profile'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const saving = ref(false)

const form = reactive({ name: '', phone: '', address: '', password: '' })

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

const loadProfile = async () => {
  if (!userStore.userInfo?.id) return
  loading.value = true
  try {
    const profile = await profileAPI.getProfile(userStore.userInfo.id)
    form.name = profile?.name || ''
    form.phone = profile?.phone || ''
    form.address = profile?.address || ''
    form.password = ''
  } catch (error) {
    console.error('加载个人信息失败:', error)
    ElMessage.error('加载个人信息失败')
  } finally {
    loading.value = false
  }
}

const saveProfile = async () => {
  if (!userStore.userInfo?.id) return
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const updated = await profileAPI.updateProfile(userStore.userInfo.id, {
      name: form.name,
      phone: form.phone,
      address: form.address,
      password: form.password
    })
    userStore.setUserInfo({ ...userStore.userInfo, ...updated })
    form.password = ''
    ElMessage.success('个人信息已更新')
  } catch (error) {
    console.error('更新个人信息失败:', error)
    ElMessage.error(typeof error?.response?.data === 'string' ? error.response.data : '更新个人信息失败')
  } finally {
    saving.value = false
  }
}

onMounted(loadProfile)
</script>

<style scoped>
.profile-page { padding: 20px; }
.header { display: flex; justify-content: space-between; align-items: center; }
.profile-form { max-width: 560px; }
.actions { margin-top: 8px; }
</style>

