<template>
  <div class="summary-page">
    <!-- 日期选择 -->
    <div class="card date-picker-card">
      <div class="picker-wrapper">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          @change="fetchSummaries"
          :teleported="false"
        />
        <el-button type="primary" @click="fetchSummaries" :loading="loading">查询</el-button>
      </div>
    </div>
    
    <!-- 趋势图表 -->
    <div class="card chart-card">
      <div class="chart-header">
        <h3>完成率趋势</h3>
        <el-radio-group v-model="trendType" size="small" @change="fetchTrend">
          <el-radio-button value="week">近7天</el-radio-button>
          <el-radio-button value="month">近30天</el-radio-button>
        </el-radio-group>
      </div>
      <div ref="chartRef" class="chart-container"></div>
    </div>
    
    <!-- 小计列表 -->
    <div class="card summary-list-card">
      <h3>每日小计记录</h3>
      
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" :size="32"><Loading /></el-icon>
      </div>
      
      <template v-else-if="summaries.length">
        <div v-for="summary in summaries" :key="summary.id || summary.summaryDate" class="summary-item">
          <div class="summary-date">
            <div class="date-day">{{ formatDay(summary.summaryDate) }}</div>
            <div class="date-month">{{ formatMonth(summary.summaryDate) }}</div>
          </div>
          
          <div class="summary-stats">
            <div class="stat">
              <span class="stat-value">{{ summary.totalCount || 0 }}</span>
              <span class="stat-label">待办总数</span>
            </div>
            <div class="stat">
              <span class="stat-value">{{ summary.completedCount || 0 }}</span>
              <span class="stat-label">已完成</span>
            </div>
            <div class="stat">
              <span class="stat-value">{{ (summary.completionRate || 0).toFixed(0) }}%</span>
              <span class="stat-label">完成率</span>
            </div>
          </div>
          
          <div class="summary-content">
            <div v-if="editingDate === summary.summaryDate" class="edit-form">
              <el-input v-model="editContent" type="textarea" :rows="3" placeholder="输入今日小结..." maxlength="500" />
              <div class="edit-actions">
                <el-button size="small" @click="editingDate = null">取消</el-button>
                <el-button type="primary" size="small" @click="handleSave(summary)" :loading="saving">保存</el-button>
              </div>
            </div>
            <div v-else class="content-display">
              <p v-if="summary.summary">{{ summary.summary }}</p>
              <p v-else class="no-content">暂无小结</p>
              <el-button type="primary" link @click="startEdit(summary)">
                <el-icon><Edit /></el-icon>
                {{ summary.summary ? '编辑' : '添加小结' }}
              </el-button>
            </div>
          </div>
        </div>
      </template>
      
      <el-empty v-else description="暂无小计记录" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { getSummaries, getTrend, saveSummary, updateSummary } from '@/api/summary'

const summaries = ref([])
const loading = ref(false)
const saving = ref(false)
const editingDate = ref(null)
const editContent = ref('')
const trendType = ref('week')
const chartRef = ref()
let chart = null

const dateRange = ref([
  dayjs().subtract(7, 'day').format('YYYY-MM-DD'),
  dayjs().format('YYYY-MM-DD')
])

const fetchSummaries = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) return
  
  // 检查日期范围是否超过31天
  const start = dayjs(dateRange.value[0])
  const end = dayjs(dateRange.value[1])
  const days = end.diff(start, 'day')
  
  if (days > 31) {
    ElMessage.warning('查询范围不能超过31天，请缩小日期范围')
    return
  }
  
  loading.value = true
  try {
    const res = await getSummaries(dateRange.value[0], dateRange.value[1])
    summaries.value = res.data.reverse()
  } finally {
    loading.value = false
  }
}

const fetchTrend = async () => {
  const res = await getTrend(trendType.value)
  renderChart(res.data)
}

const renderChart = (data) => {
  if (!chart) chart = echarts.init(chartRef.value)
  
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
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
      {
        name: '完成率', type: 'line', yAxisIndex: 1, data: data.completionRates,
        itemStyle: { color: '#E6A23C' }, smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(230, 162, 60, 0.3)' },
            { offset: 1, color: 'rgba(230, 162, 60, 0.05)' }
          ])
        }
      }
    ]
  }
  chart.setOption(option)
}

const startEdit = (summary) => {
  editingDate.value = summary.summaryDate
  editContent.value = summary.summary || ''
}

const handleSave = async (summary) => {
  saving.value = true
  try {
    if (summary.id) {
      await updateSummary(summary.id, { summary: editContent.value })
    } else {
      await saveSummary({ summaryDate: summary.summaryDate, summary: editContent.value })
    }
    ElMessage.success('保存成功')
    editingDate.value = null
    fetchSummaries()
  } finally {
    saving.value = false
  }
}

const formatDay = (date) => dayjs(date).format('DD')
const formatMonth = (date) => dayjs(date).format('YYYY年MM月')

const handleResize = () => chart?.resize()

// 快捷键处理
const handleKeydown = (e) => {
  // Ctrl+S 保存小结
  if (e.ctrlKey && e.key === 's') {
    e.preventDefault()
    if (editingDate.value) {
      const summary = summaries.value.find(s => s.summaryDate === editingDate.value)
      if (summary) handleSave(summary)
    }
  }
}

onMounted(async () => {
  await fetchSummaries()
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
.summary-page {
  max-width: 1200px;
  margin: 0 auto;
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;
  
  h3 {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 16px;
  }
}

.date-picker-card {
  .picker-wrapper {
    display: flex;
    gap: 12px;
    align-items: center;
    flex-wrap: wrap;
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
    h3 { margin: 0; }
  }
  .chart-container { height: 320px; }
}

.summary-list-card {
  .loading-container {
    display: flex;
    justify-content: center;
    padding: 40px 0;
    color: #409EFF;
  }
  
  .summary-item {
    display: flex;
    gap: 24px;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 12px;
    margin-bottom: 16px;
    transition: background 0.2s;
    
    &:hover { background: #ebeef5; }
    &:last-child { margin-bottom: 0; }
    
    .summary-date {
      min-width: 80px;
      text-align: center;
      flex-shrink: 0;
      
      .date-day {
        font-size: 32px;
        font-weight: 700;
        color: #409EFF;
        line-height: 1;
      }
      .date-month {
        font-size: 12px;
        color: #909399;
        margin-top: 6px;
      }
    }
    
    .summary-stats {
      display: flex;
      gap: 20px;
      flex-shrink: 0;
      
      .stat {
        text-align: center;
        .stat-value {
          display: block;
          font-size: 22px;
          font-weight: 600;
          color: #303133;
        }
        .stat-label {
          font-size: 12px;
          color: #909399;
        }
      }
    }
    
    .summary-content {
      flex: 1;
      min-width: 0;
      
      .content-display {
        p {
          font-size: 14px;
          color: #606266;
          line-height: 1.6;
          margin-bottom: 8px;
          word-break: break-word;
          
          &.no-content {
            color: #c0c4cc;
            font-style: italic;
          }
        }
      }
      
      .edit-form {
        .edit-actions {
          margin-top: 12px;
          display: flex;
          gap: 8px;
          justify-content: flex-end;
        }
      }
    }
  }
}

/* 平板适配 */
@media (max-width: 992px) {
  .summary-item {
    flex-wrap: wrap;
    
    .summary-date { min-width: 60px; }
    .summary-stats { gap: 16px; }
    .summary-content { width: 100%; flex-basis: 100%; }
  }
}

/* 手机适配 */
@media (max-width: 768px) {
  .card { padding: 16px; }
  
  .date-picker-card .picker-wrapper {
    flex-direction: column;
    align-items: stretch;
    
    .el-date-editor { width: 100% !important; }
    .el-button { width: 100%; }
  }
  
  .chart-card {
    .chart-header { flex-direction: column; align-items: flex-start; }
    .chart-container { height: 260px; }
  }
  
  .summary-item {
    flex-direction: column;
    gap: 16px;
    padding: 16px;
    
    .summary-date {
      display: flex;
      align-items: center;
      gap: 12px;
      text-align: left;
      
      .date-day { font-size: 28px; }
      .date-month { margin-top: 0; }
    }
    
    .summary-stats {
      justify-content: space-around;
      padding: 12px 0;
      border-top: 1px solid #e4e7ed;
      border-bottom: 1px solid #e4e7ed;
      
      .stat .stat-value { font-size: 20px; }
    }
  }
}

@media (max-width: 480px) {
  .summary-stats {
    gap: 12px !important;
    .stat .stat-value { font-size: 18px !important; }
  }
}
</style>
