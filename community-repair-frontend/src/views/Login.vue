<template>
  <div class="login-container">
    <div class="login-form">
      <h2>社区报修系统</h2>
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            size="large"
            :prefix-icon="Lock"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            style="width: 100%"
            :loading="loading"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="test-accounts">
        <h4>测试账号：</h4>
        <p>管理员: admin / admin123</p>
        <p>居民: resident1 / resident123</p>
        <p>维修工: worker1 / worker123</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
})

const handleLogin = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate()
  if (!valid) return

  loading.value = true

  try {
    const result = await userStore.login(form)

    if (result.success) {
      ElMessage.success('登录成功！')
      // 立即跳转，不等待任何异步操作
      redirectByRole(result.user.role)
    } else {
      ElMessage.error(result.message || '登录失败')
    }
  } catch (error) {
    console.error('登录过程中发生错误:', error)
    ElMessage.error('登录过程中发生错误')
  } finally {
    loading.value = false
  }
}

const redirectByRole = (role) => {
  // 使用 setTimeout 确保跳转在下一个事件循环中执行
  setTimeout(() => {
    switch (role) {
      case 'ADMIN':
        router.push('/admin/dashboard')
        break
      case 'WORKER':
        router.push('/worker/dashboard')
        break
      case 'RESIDENT':
        router.push('/resident/dashboard')
        break
      default:
        router.push('/resident/dashboard')
    }
  }, 0)
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-form {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
}

.login-form h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.test-accounts {
  margin-top: 20px;
  padding: 15px;
  background: #f5f5f5;
  border-radius: 5px;
  font-size: 12px;
}

.test-accounts h4 {
  margin-bottom: 10px;
  color: #666;
}

.test-accounts p {
  margin: 5px 0;
  color: #888;
}
</style>
