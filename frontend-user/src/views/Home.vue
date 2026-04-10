<template>
  <div class="home-page">
    <!-- 今日统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #409EFF, #66b1ff);">
          <el-icon :size="24"><List /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalCount || 0 }}</div>
          <div class="stat-label">今日待办</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #67C23A, #85ce61);">
          <el-icon :size="24"><Check /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.completedCount || 0 }}</div>
          <div class="stat-label">已完成</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #E6A23C, #f0c78a);">
          <el-icon :size="24"><Loading /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.inProgressCount || 0 }}</div>
          <div class="stat-label">进行中</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #909399, #b4b4b4);">
          <el-icon :size="24"><Clock /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ (stats.completionRate || 0).toFixed(0) }}%</div>
          <div class="stat-label">完成率</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #667eea, #764ba2);">
          <el-icon :size="24"><VideoPlay /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ pomodoroStats.pomodoroCount || 0 }}</div>
          <div class="stat-label">番茄钟</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb, #f5576c);">
          <el-icon :size="24"><StarOn /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ pomodoroStats.totalFocusMinutes || 0 }}</div>
          <div class="stat-label">专注分钟</div>
        </div>
      </div>
    </div>
    
    <div class="content-row">
      <!-- 快速添加 -->
      <div class="card quick-add-card">
        <h3>快速添加待办</h3>
        <div class="quick-add-form">
          <el-input 
            v-model="quickTitle" 
            placeholder="输入待办标题，按 Enter 快速添加"
            size="large"
            @keyup.enter="handleQuickAdd"
          >
            <template #append>
              <el-button :icon="Plus" @click="handleQuickAdd" :loading="adding" />
            </template>
          </el-input>
        </div>
      </div>
      
      <!-- 今日小结 -->
      <div class="card summary-card">
        <h3>今日小结</h3>
        <el-input
          v-model="summary"
          type="textarea"
          :rows="4"
          placeholder="记录今天的工作总结..."
          maxlength="500"
          show-word-limit
        />
        <el-button 
          type="primary" 
          style="margin-top: 12px;"
          @click="handleSaveSummary"
          :loading="savingSummary"
        >
          保存小结
        </el-button>
      </div>
    </div>
    
    <div class="content-row">
      <!-- 趋势图表 -->
      <div class="card chart-card">
        <div class="chart-header">
          <h3>完成趋势</h3>
          <el-radio-group v-model="trendType" size="small" @change="fetchTrend">
            <el-radio-button value="week">近7天</el-radio-button>
            <el-radio-button value="month">近30天</el-radio-button>
          </el-radio-group>
        </div>
        <div ref="chartRef" class="chart-container"></div>
      </div>
      
      <!-- 耗时Top3 -->
      <div class="card top-card">
        <h3>今日耗时 Top3</h3>
        <div v-if="stats.topTodos?.length" class="top-list">
          <div v-for="(todo, index) in stats.topTodos" :key="todo.id" class="top-item">
            <div class="top-rank" :class="`rank-${index + 1}`">{{ index + 1 }}</div>
            <div class="top-info">
              <div class="top-title">{{ todo.title }}</div>
              <div class="top-time">耗时: {{ calculateDuration(todo.createdAt, todo.completedAt) }}</div>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无已完成的待办" :image-size="80" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Loading } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { getTodayStats, getTrend, saveSummary } from '@/api/summary'
import { createTodo } from '@/api/todo'
import { getPomodoroTodayStats } from '@/api/pomodoro'

const stats = ref({})
const pomodoroStats = ref({})
const quickTitle = ref('')
const summary = ref('')
const adding = ref(false)
const savingSummary = ref(false)
const trendType = ref('week')
const chartRef = ref()
let chart = null

const fetchStats = async () => {
  const res = await getTodayStats()
  stats.value = res.data
  summary.value = res.data.summary || ''
}

const fetchPomodoroStats = async () => {
  try {
    const res = await getPomodoroTodayStats()
    pomodoroStats.value = res.data || {}
  } catch (e) {
    console.error('Failed to fetch pomodoro stats:', e)
  }
}

const fetchTrend = async () => {
  const res = await getTrend(trendType.value)
  renderChart(res.data)
}

const renderChart = (data) => {
  if (!chart) chart = echarts.init(chartRef.value)
  
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: ['待办总数', '已完成', '完成率'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '15%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.dates.map(d => dayjs(d).format('MM-DD')),
      axisLabel: { color: '#909399', fontSize: 11 }
    },
    yAxis: [
      { type: 'value', name: '数量', axisLabel: { color: '#909399' } },
      { type: 'value', name: '完成率', max: 100, axisLabel: { color: '#909399', formatter: '{value}%' } }
    ],
    series: [
      { name: '待办总数', type: 'bar', data: data.totalCounts, itemStyle: { color: '#409EFF' } },
      { name: '已完成', type: 'bar', data: data.completedCounts, itemStyle: { color: '#67C23A' } },
      { name: '完成率', type: 'line', yAxisIndex: 1, data: data.completionRates, itemStyle: { color: '#E6A23C' }, smooth: true }
    ]
  }
  chart.setOption(option)
}

const handleQuickAdd = async () => {
  if (!quickTitle.value.trim()) return
  adding.value = true
  try {
    await createTodo({ title: quickTitle.value.trim() })
    ElMessage.success('添加成功')
    quickTitle.value = ''
    fetchStats()
  } finally {
    adding.value = false
  }
}

const handleSaveSummary = async () => {
  savingSummary.value = true
  try {
    await saveSummary({ summary: summary.value })
    ElMessage.success('保存成功')
  } finally {
    savingSummary.value = false
  }
}

const calculateDuration = (start, end) => {
  if (!start || !end) return '-'
  const minutes = dayjs(end).diff(dayjs(start), 'minute')
  if (minutes < 60) return `${minutes}分钟`
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return `${hours}小时${mins}分钟`
}

const handleResize = () => chart?.resize()

// 快捷键处理
const handleKeydown = (e) => {
  // Ctrl+S 保存小结
  if (e.ctrlKey && e.key === 's') {
    e.preventDefault()
    handleSaveSummary()
  }
}

onMounted(async () => {
  await fetchStats()
  await fetchPomodoroStats()
  await nextTick()
  await fetchTrend()
  window.addEventListener('resize', handleResize)
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  window.removeEventListener('keydown', handleKeydown)
  chart?.dispose()
})
</script>

<style lang="scss" scoped>
.home-page {
  max-width: 1400px;
  margin: 0 auto;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: transform 0.2s, box-shadow 0.2s;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }
  
  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    flex-shrink: 0;
  }
  
  .stat-info {
    .stat-value {
      font-size: 28px;
      font-weight: 700;
      color: #303133;
      line-height: 1.2;
    }
    .stat-label {
      font-size: 13px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.content-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  
  h3 {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 16px;
  }
}

.chart-card {
  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    flex-wrap: wrap;
    gap: 12px;
    h3 { margin-bottom: 0; }
  }
  .chart-container { height: 280px; }
}

.top-card {
  .top-list {
    .top-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 14px;
      background: #f5f7fa;
      border-radius: 10px;
      margin-bottom: 12px;
      transition: background 0.2s;
      
      &:hover { background: #ebeef5; }
      &:last-child { margin-bottom: 0; }
      
      .top-rank {
        width: 28px;
        height: 28px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-weight: 600;
        font-size: 14px;
        flex-shrink: 0;
        
        &.rank-1 { background: linear-gradient(135deg, #f56c6c, #e74c3c); color: #fff; }
        &.rank-2 { background: linear-gradient(135deg, #e6a23c, #f39c12); color: #fff; }
        &.rank-3 { background: linear-gradient(135deg, #409eff, #66b1ff); color: #fff; }
      }
      
      .top-info {
        flex: 1;
        min-width: 0;
        .top-title {
          font-size: 14px;
          color: #303133;
          margin-bottom: 4px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }
        .top-time { font-size: 12px; color: #909399; }
      }
    }
  }
}

/* 平板适配 */
@media (max-width: 1200px) {
  .stats-row { grid-template-columns: repeat(3, 1fr); }
}

@media (max-width: 992px) {
  .stats-row { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 992px) {
  .content-row { grid-template-columns: 1fr; }
}

/* 手机适配 */
@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
  
  .stat-card {
    padding: 16px;
    .stat-icon { width: 48px; height: 48px; border-radius: 12px; }
    .stat-info {
      .stat-value { font-size: 24px; }
      .stat-label { font-size: 12px; }
    }
  }
  
  .card { padding: 16px; }
  .chart-card .chart-container { height: 240px; }
}

@media (max-width: 480px) {
  .stats-row { gap: 10px; }
  
  .stat-card {
    padding: 14px;
    gap: 12px;
    .stat-icon { width: 42px; height: 42px; }
    .stat-info .stat-value { font-size: 20px; }
  }
  
  .chart-card {
    .chart-header { flex-direction: column; align-items: flex-start; }
    .chart-container { height: 220px; }
  }
}
</style>
