<template>
  <div class="pomodoro-page">
    <el-row :gutter="20">
      <el-col :xs="24" :md="14">
        <el-card class="timer-card" shadow="hover">
          <div class="timer-container">
            <div class="timer-display" :class="{ running: isRunning, interrupted: isInterrupted }">
              <div class="time-display">{{ formatTime(remainingTime) }}</div>
              <div class="timer-label">{{ currentPhase === 'work' ? '专注时间' : '休息时间' }}</div>
            </div>
            
            <div class="timer-controls">
              <el-button v-if="!isRunning && !isInterrupted && !isCompleted" type="primary" size="large" @click="startPomodoro" :loading="starting" :disabled="!currentPomodoroId">
                <el-icon><VideoPlay /></el-icon>
                开始
              </el-button>
              <el-button v-if="isRunning" type="danger" size="large" @click="interruptPomodoro" :loading="interrupting">
                <el-icon><Close /></el-icon>
                中断
              </el-button>
              <el-button v-if="isInterrupted || isCompleted" type="primary" size="large" @click="resetPomodoro">
                <el-icon><Refresh /></el-icon>
                新番茄钟
              </el-button>
            </div>
          </div>
          
          <el-divider />
          
          <div class="pomodoro-settings">
            <el-form :model="pomodoroForm" label-position="top">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="工作时长（分钟）">
                    <el-slider v-model="pomodoroForm.workDuration" :min="1" :max="120" show-input />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="休息时长（分钟）">
                    <el-slider v-model="pomodoroForm.breakDuration" :min="1" :max="60" show-input />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="关联待办事项（可选）">
                <el-select 
                  v-model="pomodoroForm.todoId" 
                  placeholder="选择要关联的待办事项" 
                  style="width: 100%" 
                  clearable
                  @change="onTodoChange"
                  :disabled="isRunning"
                >
                  <el-option 
                    v-for="todo in activeTodos" 
                    :key="todo.id" 
                    :label="todo.title" 
                    :value="todo.id" 
                  />
                </el-select>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :md="10">
        <el-card class="stats-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>今日专注</span>
            </div>
          </template>
          <div class="today-stats">
            <div class="stat-item">
              <div class="stat-value">{{ todayStats.pomodoroCount || 0 }}</div>
              <div class="stat-label">完成番茄钟</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ todayStats.totalFocusMinutes || 0 }}</div>
              <div class="stat-label">专注分钟数</div>
            </div>
          </div>
        </el-card>
        
        <el-card class="history-card" shadow="hover" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>最近记录</span>
              <el-date-picker 
                v-model="dateRange" 
                type="daterange" 
                range-separator="至" 
                start-placeholder="开始日期" 
                end-placeholder="结束日期"
                size="small"
                @change="fetchHistory"
              />
            </div>
          </template>
          
          <div v-loading="loadingHistory" class="history-list">
            <div v-if="historyList.length === 0" class="empty-history">
              <el-empty description="暂无番茄钟记录" image-size="80" />
            </div>
            <div v-else v-for="record in historyList" :key="record.id" class="history-item">
              <div class="history-item-left">
                <el-tag 
                  :type="record.status === 'COMPLETED' ? 'success' : record.status === 'INTERRUPTED' ? 'danger' : 'info'"
                  size="small"
                >
                  {{ record.status === 'COMPLETED' ? '完成' : record.status === 'INTERRUPTED' ? '中断' : '进行中' }}
                </el-tag>
                <span class="history-title" v-if="record.todoTitle">{{ record.todoTitle }}</span>
                <span v-else class="history-title text-muted">自由番茄钟</span>
              </div>
              <div class="history-item-right">
                <span class="history-time">{{ formatRecordTime(record) }}</span>
                <span class="history-duration">{{ record.actualDuration || 0 }} 分钟</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { VideoPlay, Close, Refresh, Clock } from '@element-plus/icons-vue'
import { 
  startPomodoro as apiStartPomodoro, 
  completePomodoro as apiCompletePomodoro, 
  interruptPomodoro as apiInterruptPomodoro,
  getPomodoroHistory, 
  getPomodoroTodayStats 
} from '@/api/pomodoro'
import { getTodos } from '@/api/todo'
import dayjs from 'dayjs'

const remainingTime = ref(25 * 60)
const isRunning = ref(false)
const isInterrupted = ref(false)
const isCompleted = ref(false)
const starting = ref(false)
const interrupting = ref(false)
const loadingHistory = ref(false)
const currentPhase = ref('work')
const currentPomodoroId = ref('')

const pomodoroForm = ref({
  workDuration: 25,
  breakDuration: 5,
  todoId: ''
})

const activeTodos = ref([])
const historyList = ref([])
const todayStats = ref({})
const dateRange = ref([])

let countdownTimer = null

const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const formatRecordTime = (record) => {
  if (record.startTime) {
    return dayjs(record.startTime).format('HH:mm')
  }
  return ''
}

const fetchActiveTodos = async () => {
  try {
    const res = await getTodos({ page: 1, size: 100, status: 'PENDING' })
    activeTodos.value = res.data?.content || res.data || []
  } catch (e) {
    console.error('Failed to fetch todos:', e)
  }
}

const startPomodoro = async () => {
  starting.value = true
  try {
    const res = await apiStartPomodoro({
      todoId: pomodoroForm.value.todoId || null,
      workDuration: pomodoroForm.value.workDuration,
      breakDuration: pomodoroForm.value.breakDuration
    })
    currentPomodoroId.value = res.data.id
    remainingTime.value = pomodoroForm.value.workDuration * 60
    isRunning.value = true
    isInterrupted.value = false
    isCompleted.value = false
    ElMessage.success('番茄钟已启动！')
    startCountdown()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '启动失败')
  } finally {
    starting.value = false
  }
}

const startCountdown = () => {
  if (countdownTimer) clearInterval(countdownTimer)
  
  countdownTimer = setInterval(() => {
    if (remainingTime.value > 0) {
      remainingTime.value--
    } else {
      completePomodoro()
    }
  }, 1000)
}

const completePomodoro = async () => {
  if (countdownTimer) clearInterval(countdownTimer)
  isRunning.value = false
  isCompleted.value = true
  
  try {
    await apiCompletePomodoro(currentPomodoroId.value)
    ElMessage.success({
      message: currentPhase.value === 'work' ? '恭喜！专注时间完成！' : '休息结束，准备好下一轮了吗？',
      duration: 3000
    })
    fetchTodayStats()
    fetchHistory()
  } catch (e) {
    console.error('Failed to complete:', e)
  }
}

const interruptPomodoro = async () => {
  try {
    await ElMessageBox.confirm('确定要中断当前番茄钟吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  
  interrupting.value = true
  try {
    await apiInterruptPomodoro(currentPomodoroId.value)
    if (countdownTimer) clearInterval(countdownTimer)
    isRunning.value = false
    isInterrupted.value = true
    ElMessage.info('番茄钟已中断')
    fetchTodayStats()
    fetchHistory()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  } finally {
    interrupting.value = false
  }
}

const resetPomodoro = () => {
  isInterrupted.value = false
  isCompleted.value = false
  isRunning.value = false
  currentPhase.value = 'work'
  currentPomodoroId.value = ''
  remainingTime.value = pomodoroForm.value.workDuration * 60
  if (countdownTimer) clearInterval(countdownTimer)
}

const onTodoChange = () => {
  if (!isRunning.value) {
    currentPomodoroId.value = ''
  }
}

const fetchTodayStats = async () => {
  try {
    const res = await getPomodoroTodayStats()
    todayStats.value = res.data || {}
  } catch (e) {
    console.error('Failed to fetch today stats:', e)
  }
}

const fetchHistory = async () => {
  loadingHistory.value = true
  try {
    const params = { page: 0, size: 10 }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dayjs(dateRange.value[0]).format('YYYY-MM-DD')
      params.endDate = dayjs(dateRange.value[1]).format('YYYY-MM-DD')
    }
    const res = await getPomodoroHistory(params)
    historyList.value = res.data?.content || res.data || []
  } catch (e) {
    console.error('Failed to fetch history:', e)
  } finally {
    loadingHistory.value = false
  }
}

watch(() => pomodoroForm.value.workDuration, (newVal) => {
  if (!isRunning.value && !isInterrupted.value && !isCompleted.value) {
    remainingTime.value = newVal * 60
    currentPomodoroId.value = ''
  }
})

onMounted(() => {
  fetchActiveTodos()
  fetchTodayStats()
  fetchHistory()
})
</script>

<style lang="scss" scoped>
.pomodoro-page {
  .timer-card {
    .timer-container {
      text-align: center;
      padding: 30px 0;
    }
    
    .timer-display {
      margin-bottom: 30px;
      padding: 40px 20px;
      border-radius: 50%;
      width: 280px;
      height: 280px;
      margin-left: auto;
      margin-right: auto;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
      box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
      transition: all 0.3s ease;
      
      &.running {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        .time-display { color: #fff; text-shadow: 0 2px 10px rgba(0,0,0,0.2); }
        .timer-label { color: rgba(255,255,255,0.9); }
      }
      
      &.interrupted {
        background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
      }
      
      .time-display {
        font-size: 56px;
        font-weight: 700;
        color: #303133;
        line-height: 1.2;
        font-variant-numeric: tabular-nums;
      }
      
      .timer-label {
        font-size: 16px;
        color: #909399;
        margin-top: 8px;
      }
    }
    
    .timer-controls {
      display: flex;
      gap: 20px;
      justify-content: center;
    }
  }
  
  .pomodoro-settings {
    padding: 10px 0;
  }
  
  .stats-card {
    .today-stats {
      display: flex;
      justify-content: space-around;
      text-align: center;
      
      .stat-item {
        .stat-value {
          font-size: 36px;
          font-weight: 700;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          -webkit-background-clip: text;
          -webkit-text-fill-color: transparent;
        }
        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }
  }
  
  .history-card {
    :deep(.el-card__header) {
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
    }
    
    .history-list {
      max-height: 400px;
      overflow-y: auto;
      
      .history-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px 0;
        border-bottom: 1px solid #ebeef5;
        
        &:last-child {
          border-bottom: none;
        }
        
        .history-item-left {
          display: flex;
          align-items: center;
          gap: 10px;
          
          .history-title {
            font-size: 14px;
            color: #303133;
            max-width: 150px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
        }
        
        .history-item-right {
          display: flex;
          align-items: center;
          gap: 10px;
          font-size: 13px;
          
          .history-time {
            color: #909399;
          }
          
          .history-duration {
            color: #409eff;
            font-weight: 500;
          }
        }
      }
    }
    
    .empty-history {
      padding: 30px 0;
    }
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

@media (max-width: 768px) {
  .pomodoro-page {
    .timer-display.running,
    .timer-display.interrupted,
    .timer-display {
      width: 220px;
      height: 220px;
    }
    .time-display {
      font-size: 44px;
    }
  }
}
</style>
