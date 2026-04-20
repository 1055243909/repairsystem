<template>
  <div class="stats-page" v-loading="loading">
    <div class="header">
      <h3>报修统计图表</h3>
      <el-button @click="loadStats" :loading="loading">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </div>

    <el-row :gutter="16" class="cards">
      <el-col :span="4" v-for="item in statItems" :key="item.key">
        <el-card>
          <div class="stat-card">
            <div class="label">{{ item.label }}</div>
            <div class="value">{{ item.value }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="charts">
      <el-col :span="12">
        <el-card>
          <template #header>状态占比图</template>
          <div class="pie" :style="pieStyle"></div>
          <div class="legend">
            <div v-for="item in chartItems" :key="item.key" class="legend-item">
              <span class="dot" :style="{ background: item.color }" />
              <span>{{ item.label }}: {{ item.value }} ({{ item.percent }}%)</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>状态柱状图</template>
          <div v-for="item in chartItems" :key="`${item.key}-bar`" class="bar-row">
            <span class="bar-label">{{ item.label }}</span>
            <div class="bar-track">
              <div class="bar-fill" :style="{ width: `${item.percent}%`, background: item.color }"></div>
            </div>
            <span class="bar-value">{{ item.value }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { adminAPI } from '@/api/admin'

const loading = ref(false)
const stats = ref({ pending: 0, approved: 0, inProgress: 0, completed: 0, rejected: 0 })

const colors = {
  pending: '#e6a23c',
  approved: '#409eff',
  inProgress: '#67c23a',
  completed: '#95d475',
  rejected: '#f56c6c'
}

const total = computed(() => Object.values(stats.value).reduce((sum, count) => sum + Number(count || 0), 0))

const chartItems = computed(() => {
  const map = [
    { key: 'pending', label: '待审批' },
    { key: 'approved', label: '已批准' },
    { key: 'inProgress', label: '维修中' },
    { key: 'completed', label: '已完成' },
    { key: 'rejected', label: '已拒绝' }
  ]
  return map.map((item) => {
    const value = Number(stats.value[item.key] || 0)
    const percent = total.value === 0 ? 0 : Math.round((value / total.value) * 100)
    return { ...item, value, percent, color: colors[item.key] }
  })
})

const statItems = computed(() => [
  { key: 'pending', label: '待审批', value: stats.value.pending },
  { key: 'approved', label: '已批准', value: stats.value.approved },
  { key: 'inProgress', label: '维修中', value: stats.value.inProgress },
  { key: 'completed', label: '已完成', value: stats.value.completed },
  { key: 'rejected', label: '已拒绝', value: stats.value.rejected },
  { key: 'total', label: '总计', value: total.value }
])

const pieStyle = computed(() => {
  if (total.value === 0) {
    return { background: '#f2f6fc' }
  }

  let offset = 0
  const segments = chartItems.value.map((item) => {
    const from = offset
    offset += item.percent
    return `${item.color} ${from}% ${offset}%`
  })

  return {
    background: `conic-gradient(${segments.join(', ')})`
  }
})

const loadStats = async () => {
  loading.value = true
  try {
    const response = await adminAPI.getRepairStats()
    stats.value = {
      pending: response?.pending || 0,
      approved: response?.approved || 0,
      inProgress: response?.inProgress || 0,
      completed: response?.completed || 0,
      rejected: response?.rejected || 0
    }
  } catch (error) {
    console.error('加载统计失败:', error)
    ElMessage.error('加载统计失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadStats)
</script>

<style scoped>
.stats-page { padding: 20px; }
.header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.cards { margin-bottom: 16px; }
.stat-card { text-align: center; }
.label { color: #909399; margin-bottom: 8px; }
.value { font-size: 22px; font-weight: 600; }
.pie {
  width: 220px;
  height: 220px;
  margin: 8px auto 16px;
  border-radius: 50%;
}
.legend { display: flex; flex-direction: column; gap: 8px; }
.legend-item { display: flex; align-items: center; gap: 8px; color: #606266; }
.dot { width: 10px; height: 10px; border-radius: 50%; }
.bar-row { display: grid; grid-template-columns: 72px 1fr 40px; align-items: center; gap: 8px; margin-bottom: 12px; }
.bar-track { background: #f2f6fc; height: 14px; border-radius: 7px; overflow: hidden; }
.bar-fill { height: 100%; border-radius: 7px; transition: width 0.3s ease; }
.bar-label, .bar-value { color: #606266; font-size: 13px; }
</style>

