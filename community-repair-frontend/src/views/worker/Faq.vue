<template>
  <div class="faq-page" v-loading="loading">
    <div class="header">
      <h3>常见问题</h3>
      <el-input v-model="keyword" placeholder="搜索问题" clearable style="width: 260px" />
    </div>

    <el-collapse v-if="filteredFaqs.length > 0">
      <el-collapse-item v-for="item in filteredFaqs" :key="item.id" :name="item.id">
        <template #title>
          <span class="question">{{ item.question }}</span>
        </template>
        <div class="answer">{{ item.answer }}</div>
      </el-collapse-item>
    </el-collapse>

    <el-empty v-else description="暂无常见问题" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { faqAPI } from '@/api/faq'

const loading = ref(false)
const keyword = ref('')
const faqs = ref([])

const filteredFaqs = computed(() => {
  const text = keyword.value.trim().toLowerCase()
  if (!text) return faqs.value
  return faqs.value.filter((item) =>
    item.question?.toLowerCase().includes(text) || item.answer?.toLowerCase().includes(text)
  )
})

const loadFaqs = async () => {
  loading.value = true
  try {
    faqs.value = await faqAPI.getActiveFaqs()
  } catch (error) {
    console.error('加载常见问题失败:', error)
    ElMessage.error('加载常见问题失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadFaqs)
</script>

<style scoped>
.faq-page { padding: 20px; }
.header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.question { font-weight: 600; }
.answer { white-space: pre-wrap; line-height: 1.7; color: #606266; }
</style>

