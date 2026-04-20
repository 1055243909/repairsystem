<template>
  <div class="layout-container">
    <el-container>
      <el-header>
        <div class="header-content">
          <h2>管理员后台</h2>
          <div class="user-info">
            <span>欢迎，管理员</span>
            <el-button type="primary" @click="handleLogout">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu router>
            <el-menu-item index="/admin/dashboard">
              <el-icon><Monitor /></el-icon>
              <span>报修管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/forum">
              <el-icon><Reading /></el-icon>
              <span>论坛管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/stats">
              <el-icon><DataAnalysis /></el-icon>
              <span>统计图表</span>
            </el-menu-item>
            <el-menu-item index="/admin/faqs">
              <el-icon><QuestionFilled /></el-icon>
              <span>常见问题</span>
            </el-menu-item>
            <el-menu-item index="/admin/assistant">
              <el-icon><ChatDotRound /></el-icon>
              <span>AI助手</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Monitor, Reading, DataAnalysis, QuestionFilled, ChatDotRound } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const handleLogout = () => {
  userStore.clearUserInfo()
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}
</style>
