<template>
  <div class="assistant-page">
    <el-card class="assistant-card">
      <template #header>
        <div class="header">
          <div>
            <h3>AI 助手</h3>
            <p>可咨询报修流程、常见问题、论坛使用和个人信息管理</p>
          </div>
          <el-tag type="success">通义千问</el-tag>
        </div>
      </template>

      <div class="chat-box" ref="chatBoxRef">
        <div
          v-for="(item, index) in messages"
          :key="index"
          :class="['message', item.role === 'user' ? 'from-user' : 'from-assistant']"
        >
          <div class="bubble">
            <div class="role">{{ item.role === 'user' ? '我' : 'AI 助手' }}</div>
            <div class="content">{{ item.content }}</div>
          </div>
        </div>
      </div>

      <div class="input-area">
        <el-input
          v-model="inputText"
          type="textarea"
          :rows="4"
          placeholder="输入你想咨询的问题，例如：如何提交报修？"
          maxlength="1000"
          show-word-limit
          @keyup.enter.ctrl="sendMessage"
        />
        <div class="actions">
          <el-button @click="fillSample('如何修改我的个人信息？')">示例1</el-button>
          <el-button @click="fillSample('空调不制冷一般怎么排查？')">示例2</el-button>
          <el-button type="primary" :loading="sending" @click="sendMessage">发送</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { aiAPI } from '@/api/ai'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const inputText = ref('')
const sending = ref(false)
const chatBoxRef = ref(null)
const messages = ref([
  { role: 'assistant', content: '你好，我是社区报修系统 AI 助手。你可以问我报修、公告、论坛、个人信息和常见问题相关内容。' }
])

const scrollToBottom = async () => {
  await nextTick()
  const el = chatBoxRef.value
  if (el) {
    el.scrollTop = el.scrollHeight
  }
}

const fillSample = (text) => {
  inputText.value = text
}

const sendMessage = async () => {
  const text = inputText.value.trim()
  if (!text) {
    ElMessage.warning('请输入问题')
    return
  }

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  await scrollToBottom()

  sending.value = true
  const replyMessage = { role: 'assistant', content: '' }
  messages.value.push(replyMessage)
  try {
    await aiAPI.chatStream({
      userId: userStore.userInfo?.id,
      userRole: userStore.userInfo?.role,
      userName: userStore.userInfo?.name,
      message: text
    }, (chunk) => {
      replyMessage.content += chunk
      void scrollToBottom()
    })

    if (!replyMessage.content.trim()) {
      replyMessage.content = 'AI 暂时没有返回结果'
    }
  } catch (error) {
    console.error('AI 助手调用失败:', error)
    replyMessage.content = typeof error?.message === 'string' && error.message.trim()
      ? error.message
      : (typeof error?.response?.data === 'string' ? error.response.data : 'AI 助手调用失败，请稍后重试')
  } finally {
    sending.value = false
    await scrollToBottom()
  }
}

onMounted(scrollToBottom)
</script>

<style scoped>
.assistant-page { padding: 20px; }
.assistant-card { max-width: 900px; margin: 0 auto; }
.header { display: flex; justify-content: space-between; align-items: center; gap: 16px; }
.header h3 { margin: 0; }
.header p { margin: 6px 0 0; color: #909399; }
.chat-box {
  height: 480px;
  overflow-y: auto;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  padding: 16px;
  background: #fafafa;
}
.message { display: flex; margin-bottom: 14px; }
.message.from-user { justify-content: flex-end; }
.message.from-assistant { justify-content: flex-start; }
.bubble {
  max-width: 78%;
  padding: 12px 14px;
  border-radius: 14px;
  white-space: pre-wrap;
  line-height: 1.7;
}
.message.from-user .bubble { background: #409eff; color: #fff; }
.message.from-assistant .bubble { background: #fff; border: 1px solid #e4e7ed; }
.role { font-size: 12px; opacity: 0.85; margin-bottom: 6px; }
.content { font-size: 14px; }
.input-area { margin-top: 16px; }
.actions { display: flex; justify-content: flex-end; gap: 8px; margin-top: 12px; }
</style>




