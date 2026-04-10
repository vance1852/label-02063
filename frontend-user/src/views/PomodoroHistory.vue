<template>
  <div class="pomodoro-history-page">
    <!-- 统计概览 -->
    <div class="stats-overview">
      <div class="stat-card primary">
        <div class="stat-icon">
          <el-icon :size="24"><Timer /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalCount || 0 }}</div>
          <div class="stat-label">累计番茄钟</div>
        </div>
      </div>
      <div class="stat-card success">
        <div class="stat-icon">
          <el-icon :size="24"><CircleCheck /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ formatDuration(stats.totalMinutes || 0) }}</div>
          <div class="stat-label">总专注时长</div>
        </div>
      </div>
      <div class="stat-card warning">
        <div class="stat-icon">
          <el-icon :size="24"><Calendar /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.weekCount || 0 }}</div>
          <div class="stat-label">本周完成</div>
        </div>
      </div>
      <div class="stat-card info">
        <div class="stat-icon">
          <el-icon :size="24"><TrendCharts /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.monthCount || 0 }}</div>
          <div class="stat-label">本月完成</div>
        </div>
      </div>
    </div>

    <!-- 趋势图表 -->
    <div class="chart-card">
      <div class="chart-header">
        <h3>专注趋势</h3>
        <el-radio-group v-model="chartPeriod" size="small" @change="loadChartData">
          <el-radio-button value="week">近7天</el-radio-button>
          <el-radio-button value="month">近30天</el-radio-button>
        </el-radio-group>
      </div>
      <div ref="chartRef" class="chart-container"></div>
    </div>

    <!-- 历史记录列表 -->
    <div class="history-section">
      <div class="section-header">
        <h3>历史记录</h3>
        <div class="filter-bar">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            size="default"
            :shortcuts="dateShortcuts"
            @change="handleDateChange"
          />
          <el-select v-model="filterStatus" placeholder="状态筛选" clearable @change="loadHistory">
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已中断" value="INTERRUPTED" />
          </el-select>
        </div>
      </div>

      <div v-if="historyList.length > 0" class="history-table">
        <div
          v-for="item in historyList"
          :key="item.id"
          class="history-item"
        >
          <div class="item-main">
            <div class="item-icon" :class="item.status.toLowerCase()">
              <el-icon v-if="item.status === 'COMPLETED'"><CircleCheck /></el-icon>
              <el-icon v-else><CircleClose /></el-icon>
            </div>
            <div class="item-info">
              <div class="item-title">{{ item.todoTitle || item.name || '自由番茄钟' }}</div>
              <div class="item-meta">
                <span class="meta-item">
                  <el-icon><Clock /></el-icon>
                  {{ formatDateTime(item.startTime) }}
                </span>
                <span class="meta-item" v-if="item.todoTitle">
                  <el-icon><Link /></el-icon>
                  关联待办
                </span>
                <span class="meta-item" v-if="item.interruptReason">
                  <el-icon><Warning /></el-icon>
                  中断原因: {{ item.interruptReason }}
                </span>
              </div>
            </div>
          </div>
          <div class="item-stats">
            <div class="duration-badge">
              <span class="actual">{{ item.actualDuration || item.plannedDuration }}分钟</span>
              <span v-if="item.actualDuration && item.actualDuration !== item.plannedDuration" class="planned">
                / {{ item.plannedDuration }}分钟
              </span>
            </div>
            <el-tag
              :type="item.status === 'COMPLETED' ? 'success' : 'danger'"
              size="small"
            >
              {{ item.status === 'COMPLETED' ? '已完成' : '已中断' }}
            </el-tag>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无历史记录" :image-size="120" />

      <!-- 分页 -->
      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="loadHistory"
          @current-change="loadHistory"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Timer,
  CircleCheck,
  CircleClose,
  Calendar,
  TrendCharts,
  Clock,
  Link,
  Warning
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getPomodoroHistory, getPomodoroStats } from '@/api/pomodoro'
import dayjs from 'dayjs'

// 统计数据
const stats = ref({})

// 图表
const chartRef = ref()
const chartPeriod = ref('week')
let chart = null

// 历史记录
const historyList = ref([])
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 筛选
const dateRange = ref([])
const filterStatus = ref('')

// 日期快捷选项
const dateShortcuts = [
  {
    text: '最近一周',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
      return [start, end]
    }
  },
  {
    text: '最近一个月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 30)
      return [start, end]
    }
  },
  {
    text: '最近三个月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 90)
      return [start, end]
    }
  }
]

onMounted(async () => {
  await loadStats()
  await nextTick()
  await loadChartData()
  await loadHistory()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
})

// 加载统计数据
const loadStats = async () => {
  try {
    const res = await getPomodoroStats()
    stats.value = res.data
  } catch (e) {
    console.error('加载统计失败:', e)
  }
}

// 加载图表数据
const loadChartData = async () => {
  try {
    const days = chartPeriod.value === 'week' ? 7 : 30
    const endDate = dayjs()
    const startDate = endDate.subtract(days - 1, 'day')

    const res = await getPomodoroHistory({
      startDate: startDate.format('YYYY-MM-DD'),
      endDate: endDate.format('YYYY-MM-DD'),
      page: 0,
      size: 1000
    })

    const list = res.data.list || []

    // 按日期分组统计
    const dateMap = new Map()
    for (let i = 0; i < days; i++) {
      const date = endDate.subtract(i, 'day').format('MM-DD')
      dateMap.set(date, { count: 0, minutes: 0 })
    }

    list.forEach(item => {
      if (item.status === 'COMPLETED') {
        const date = dayjs(item.startTime).format('MM-DD')
        if (dateMap.has(date)) {
          const data = dateMap.get(date)
          data.count++
          data.minutes += item.actualDuration || item.plannedDuration || 0
        }
      }
    })

    const dates = Array.from(dateMap.keys()).reverse()
    const counts = dates.map(date => dateMap.get(date).count)
    const minutes = dates.map(date => dateMap.get(date).minutes)

    renderChart(dates, counts, minutes)
  } catch (e) {
    console.error('加载图表数据失败:', e)
  }
}

// 渲染图表
const renderChart = (dates, counts, minutes) => {
  if (!chart) chart = echarts.init(chartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['番茄钟数量', '专注时长(分钟)'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: { color: '#909399', fontSize: 11 }
    },
    yAxis: [
      {
        type: 'value',
        name: '数量',
        position: 'left',
        axisLabel: { color: '#909399' }
      },
      {
        type: 'value',
        name: '分钟',
        position: 'right',
        axisLabel: { color: '#909399' }
      }
    ],
    series: [
      {
        name: '番茄钟数量',
        type: 'bar',
        data: counts,
        itemStyle: { color: '#409EFF', borderRadius: [4, 4, 0, 0] }
      },
      {
        name: '专注时长(分钟)',
        type: 'line',
        yAxisIndex: 1,
        data: minutes,
        itemStyle: { color: '#67C23A' },
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
          ])
        }
      }
    ]
  }
  chart.setOption(option)
}

// 加载历史记录
const loadHistory = async () => {
  try {
    const params = {
      page: page.value - 1,
      size: pageSize.value
    }

    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }

    const res = await getPomodoroHistory(params)
    let list = res.data.list || []

    // 前端状态筛选
    if (filterStatus.value) {
      list = list.filter(item => item.status === filterStatus.value)
    }

    historyList.value = list
    total.value = res.data.total
  } catch (e) {
    ElMessage.error('加载历史记录失败')
  }
}

// 日期变化处理
const handleDateChange = () => {
  page.value = 1
  loadHistory()
}

// 窗口大小变化处理
const handleResize = () => {
  chart?.resize()
}

// 格式化日期时间
const formatDateTime = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 格式化时长
const formatDuration = (minutes) => {
  if (minutes < 60) {
    return `${minutes}分钟`
  }
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return mins > 0 ? `${hours}小时${mins}分钟` : `${hours}小时`
}
</script>

<style lang="scss" scoped>
.pomodoro-history-page {
  max-width: 1200px;
  margin: 0 auto;
}

.stats-overview {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;

  .stat-card {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

    &.primary .stat-icon { background: linear-gradient(135deg, #409EFF, #66b1ff); }
    &.success .stat-icon { background: linear-gradient(135deg, #67C23A, #85ce61); }
    &.warning .stat-icon { background: linear-gradient(135deg, #E6A23C, #f0c78a); }
    &.info .stat-icon { background: linear-gradient(135deg, #909399, #b4b4b4); }

    .stat-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      flex-shrink: 0;
    }

    .stat-info {
      .stat-value {
        font-size: 24px;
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
}

.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;

  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin: 0;
    }
  }

  .chart-container {
    height: 280px;
  }
}

.history-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    flex-wrap: wrap;
    gap: 16px;

    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin: 0;
    }

    .filter-bar {
      display: flex;
      gap: 12px;
      align-items: center;
      flex-wrap: wrap;
    }
  }

  .history-table {
    .history-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px;
      background: #f5f7fa;
      border-radius: 10px;
      margin-bottom: 12px;
      transition: background 0.2s;

      &:hover {
        background: #ebeef5;
      }

      &:last-child {
        margin-bottom: 0;
      }

      .item-main {
        display: flex;
        align-items: center;
        gap: 12px;
        flex: 1;
        min-width: 0;

        .item-icon {
          width: 40px;
          height: 40px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;

          &.completed {
            background: #f0f9ff;
            color: #67C23A;
          }

          &.interrupted {
            background: #fef0f0;
            color: #F56C6C;
          }
        }

        .item-info {
          flex: 1;
          min-width: 0;

          .item-title {
            font-size: 15px;
            font-weight: 500;
            color: #303133;
            margin-bottom: 6px;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
          }

          .item-meta {
            display: flex;
            flex-wrap: wrap;
            gap: 12px;
            font-size: 13px;
            color: #909399;

            .meta-item {
              display: flex;
              align-items: center;
              gap: 4px;

              .el-icon {
                font-size: 14px;
              }
            }
          }
        }
      }

      .item-stats {
        display: flex;
        align-items: center;
        gap: 12px;
        flex-shrink: 0;

        .duration-badge {
          text-align: right;

          .actual {
            font-size: 16px;
            font-weight: 600;
            color: #303133;
          }

          .planned {
            font-size: 12px;
            color: #909399;
            margin-left: 4px;
          }
        }
      }
    }
  }

  .pagination-wrapper {
    margin-top: 24px;
    display: flex;
    justify-content: flex-end;
  }
}

/* 平板适配 */
@media (max-width: 992px) {
  .stats-overview {
    grid-template-columns: repeat(2, 1fr);
  }
}

/* 手机适配 */
@media (max-width: 768px) {
  .stats-overview {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;

    .stat-card {
      padding: 16px;
      gap: 12px;

      .stat-icon {
        width: 40px;
        height: 40px;
      }

      .stat-info {
        .stat-value {
          font-size: 20px;
        }

        .stat-label {
          font-size: 12px;
        }
      }
    }
  }

  .chart-card {
    .chart-container {
      height: 240px;
    }
  }

  .history-section {
    .section-header {
      flex-direction: column;
      align-items: flex-start;

      .filter-bar {
        width: 100%;

        .el-date-editor {
          width: 100% !important;
        }

        .el-select {
          width: 100%;
        }
      }
    }

    .history-table {
      .history-item {
        flex-direction: column;
        align-items: flex-start;
        gap: 12px;

        .item-main {
          width: 100%;
        }

        .item-stats {
          width: 100%;
          justify-content: space-between;
        }
      }
    }

    .pagination-wrapper {
      justify-content: center;
    }
  }
}

@media (max-width: 480px) {
  .stats-overview {
    grid-template-columns: 1fr;
  }
}
</style>
