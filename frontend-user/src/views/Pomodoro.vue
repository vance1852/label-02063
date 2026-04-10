<template>
  <div class="pomodoro-page">
    <el-row :gutter="20">
      <el-col :xs="24" :md="12">
        <div class="card timer-card">
          <h3 class="card-title">番茄钟</h3>
          
          <div class="timer-display">
            <div class="timer-circle">
              <svg viewBox="0 0 200 200">
                <circle class="progress-bg" cx="100" cy="100" r="90"></circle>
                <circle 
                  class="progress-fill" 
                  cx="100" cy="100" r="90"
                  :stroke-dasharray="circumference"
                  :stroke-dashoffset="progressOffset"
                  :style="{ stroke: timerType === 'work' ? '#67C23A' : '#409EFF' }"
                ></circle>
              </svg>
              <div class="timer-content">
                <div class="timer-type">{{ timerType === 'work' ? '专注时间' : '休息时间' }}</div>
                <div class="timer-value">{{ formatTime(timeLeft) }}</div>
              </div>
            </div>
          </div>
          
          <el-form :model="startForm" class="start-form">
            <el-row :gutter="10">
              <el-col :span="12">
                <el-form-item label="关联待办">
                  <el-select 
                    v-model="startForm.todoId" 
                    placeholder="选择关联的待办 (可选)"
                    clearable
                    style="width: 100%"
                    :disabled="isRunning"
                  >
                    <el-option 
                      v-for="todo in todoList" 
                      :key="todo.id"
                      :label="todo.title"
                      :value="todo.id"
                    ></el-option>
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="工作(分)">
                  <el-input-number 
                    v-model="userSettings.pomodoroWorkDuration" 
                    :min="1" :max="120"
                    :disabled="isRunning"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="休息(分)">
                  <el-input-number 
                    v-model="userSettings.pomodoroBreakDuration" 
                    :min="1" :max="30"
                    :disabled="isRunning"
                  />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
          
          <div class="timer-controls">
            <el-button 
              v-if="!isRunning" 
              type="primary" 
              size="large"
              @click="handleStart('work')"
              :loading="starting"
            >
              <el-icon><VideoPlay /></el-icon>
              开始专注
            </el-button>
            <el-button 
              v-if="!isRunning" 
              size="large"
              @click="handleStart('break')"
              :loading="starting"
            >
              <el-icon><CoffeeCup /></el-icon>
              开始休息
            </el-button>
            <template v-else>
              <el-button 
                type="success" 
                size="large"
                @click="handleComplete"
                :loading="completing"
              >
                <el-icon><CircleCheck /></el-icon>
                完成
              </el-button>
              <el-button 
                type="danger" 
                size="large"
                @click="handleInterrupt"
                :loading="interrupting"
              >
                <el-icon><VideoPause /></el-icon>
                中断
              </el-button>
            </template>
          </div>
        </div>
        
        <div class="card stats-card">
          <h3 class="card-title">今日统计</h3>
          <div class="today-stats">
            <div class="stat-item">
              <div class="stat-value primary">{{ todayStats.completedCount || 0 }}</div>
              <div class="stat-label">完成番茄钟</div>
            </div>
            <div class="stat-item">
              <div class="stat-value success">{{ todayStats.totalFocusMinutes || 0 }}</div>
              <div class="stat-label">专注分钟</div>
            </div>
            <div class="stat-item">
              <div class="stat-value warning">{{ todayStats.interruptedCount || 0 }}</div>
              <div class="stat-label">中断次数</div>
            </div>
          </div>
        </div>
      </el-col>
      
      <el-col :xs="24" :md="12">
        <div class="card history-card">
          <h3 class="card-title">历史记录</h3>
          <el-table 
            :data="historyList" 
            :loading="historyLoading"
            stripe
            style="width: 100%"
          >
            <el-table-column prop="type" label="类型" width="80">
              <template #default="scope">
                <el-tag :type="scope.row.type === 'work' ? 'success' : 'info'" size="small">
                  {{ scope.row.type === 'work' ? '专注' : '休息' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="todoTitle" label="关联待办" show-overflow-tooltip />
            <el-table-column prop="actualDuration" label="时长(分)" width="90" />
            <el-table-column prop="status" label="状态" width="90">
              <template #default="scope">
                <el-tag 
                  :type="scope.row.status === 'COMPLETED' ? 'success' : scope.row.status === 'INTERRUPTED' ? 'danger' : 'warning'" 
                  size="small"
                >
                  {{ scope.row.status === 'COMPLETED' ? '完成' : scope.row.status === 'INTERRUPTED' ? '中断' : '进行中' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="时间" width="160">
              <template #default="scope">
                {{ formatDateTime(scope.row.startTime) }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { VideoPlay, CoffeeCup, CircleCheck, VideoPause } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { 
  getSettings, 
  updateSettings,
  startPomodoro, 
  completePomodoro, 
  interruptPomodoro,
  getPomodoroHistory,
  getTodayStats 
} from '@/api/pomodoro'
import { getMyTodos } from '@/api/todo'

const todoList = ref([])
const userSettings = ref({ pomodoroWorkDuration: 25, pomodoroBreakDuration: 5 })
const isRunning = ref(false)
const timerType = ref('work')
const timeLeft = ref(25 * 60)
const currentPomodoro = ref(null)
const starting = ref(false)
const completing = ref(false)
const interrupting = ref(false)
const startForm = ref({ todoId: null })
const historyList = ref([])
const historyLoading = ref(false)
const todayStats = ref({})

let timerInterval = null

const circumference = 2 * Math.PI * 90
const progressOffset = computed(() => {
  const totalTime = timerType.value === 'work' 
    ? userSettings.value.pomodoroWorkDuration * 60 
    : userSettings.value.pomodoroBreakDuration * 60
  const progress = timeLeft.value / totalTime
  return circumference * (1 - progress)
})

const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const formatDateTime = (date) => {
  if (!date) return '-'
  return dayjs(date).format('MM-DD HH:mm')
}

const fetchTodoList = async () => {
  try {
    const res = await getMyTodos({ page: 1, size: 100, status: 'PENDING' })
    todoList.value = res.data.content || []
  } catch (e) {
    console.error('Failed to fetch todos:', e)
  }
}

const fetchUserSettings = async () => {
  try {
    const res = await getSettings()
    userSettings.value = res.data
  } catch (e) {
    console.error('Failed to fetch settings:', e)
  }
}

const fetchHistory = async () => {
  historyLoading.value = true
  try {
    const res = await getPomodoroHistory({ page: 1, size: 20 })
    historyList.value = res.data.content || []
  } catch (e) {
    console.error('Failed to fetch history:', e)
  } finally {
    historyLoading.value = false
  }
}

const fetchTodayStats = async () => {
  try {
    const res = await getTodayStats()
    todayStats.value = res.data
  } catch (e) {
    console.error('Failed to fetch today stats:', e)
  }
}

const handleStart = async (type) => {
  starting.value = true
  try {
    const duration = type === 'work' 
      ? userSettings.value.pomodoroWorkDuration 
      : userSettings.value.pomodoroBreakDuration
    
    timeLeft.value = duration * 60
    timerType.value = type
    
    const res = await startPomodoro({
      todoId: startForm.value.todoId,
      duration,
      type
    })
    currentPomodoro.value = res.data
    isRunning.value = true
    startTimer()
    ElMessage.success('番茄钟已启动！')
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '启动失败')
  } finally {
    starting.value = false
  }
}

const startTimer = () => {
  stopTimer()
  timerInterval = setInterval(() => {
    if (timeLeft.value > 0) {
      timeLeft.value--
    } else {
      handleComplete()
    }
  }, 1000)
}

const stopTimer = () => {
  if (timerInterval) {
    clearInterval(timerInterval)
    timerInterval = null
  }
}

const handleComplete = async () => {
  if (!currentPomodoro.value) {
    stopTimer()
    isRunning.value = false
    fetchHistory()
    fetchTodayStats()
    return
  }
  completing.value = true
  try {
    await completePomodoro(currentPomodoro.value.id)
    stopTimer()
    isRunning.value = false
    currentPomodoro.value = null
    ElMessage.success('番茄钟完成！做得好！')
    fetchHistory()
    fetchTodayStats()
  } catch (e) {
    ElMessage.error('操作失败')
  } finally {
    completing.value = false
  }
}

const handleInterrupt = async () => {
  if (!currentPomodoro.value) {
    stopTimer()
    isRunning.value = false
    return
  }
  interrupting.value = true
  try {
    await interruptPomodoro(currentPomodoro.value.id)
    stopTimer()
    isRunning.value = false
    currentPomodoro.value = null
    ElMessage.info('番茄钟已中断')
    fetchHistory()
    fetchTodayStats()
  } catch (e) {
    ElMessage.error('操作失败')
  } finally {
    interrupting.value = false
  }
}

onMounted(() => {
  fetchTodoList()
  fetchUserSettings()
  fetchHistory()
  fetchTodayStats()
})
</script>

<style lang="scss" scoped>
.pomodoro-page {
  max-width: 1400px;
  margin: 0 auto;
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.timer-card {
  text-align: center;
}

.timer-display {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
}

.timer-circle {
  position: relative;
  width: 200px;
  height: 200px;
  
  svg {
    transform: rotate(-90deg);
    
    .progress-bg {
      fill: none;
      stroke: #ebeef5;
      stroke-width: 8;
    }
    
    .progress-fill {
      fill: none;
      stroke-width: 8;
      stroke-linecap: round;
      transition: stroke-dashoffset 0.3s ease;
    }
  }
}

.timer-content {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  
  .timer-type {
    font-size: 14px;
    color: #909399;
    margin-bottom: 8px;
  }
  
  .timer-value {
    font-size: 42px;
    font-weight: 700;
    color: #303133;
    font-family: 'Courier New', monospace;
  }
}

.start-form {
  margin-bottom: 24px;
}

.timer-controls {
  display: flex;
  gap: 12px;
  justify-content: center;
  flex-wrap: wrap;
}

.today-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  text-align: center;
  
  .stat-item {
    padding: 16px;
    background: #f5f7fa;
    border-radius: 10px;
    
    .stat-value {
      font-size: 32px;
      font-weight: 700;
      
      &.primary { color: #409EFF; }
      &.success { color: #67C23A; }
      &.warning { color: #E6A23C; }
    }
    
    .stat-label {
      font-size: 13px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.history-card {
  min-height: 500px;
}

:deep(.el-form-item) {
  margin-bottom: 18px;
}

:deep(.el-form-item__label) {
  font-size: 13px;
  color: #606266;
}

@media (max-width: 768px) {
  .card {
    padding: 16px;
  }
  
  .today-stats {
    grid-template-columns: 1fr;
  }
}
</style>