<template>
  <div class="pomodoro-page">
    <!-- 计时器卡片 -->
    <div class="timer-card">
      <div class="timer-header">
        <el-radio-group v-model="timerMode" size="large" :disabled="isRunning">
          <el-radio-button value="work">专注</el-radio-button>
          <el-radio-button value="break">休息</el-radio-button>
        </el-radio-group>
      </div>

      <div class="timer-display">
        <div class="timer-circle" :class="{ 'work-mode': timerMode === 'work', 'break-mode': timerMode === 'break' }">
          <div class="timer-time">{{ formattedTime }}</div>
          <div class="timer-status">{{ statusText }}</div>
        </div>
      </div>

      <div class="timer-controls">
        <el-button
          v-if="!isRunning"
          type="primary"
          size="large"
          :icon="VideoPlay"
          @click="startTimer"
        >
          开始
        </el-button>
        <template v-else>
          <el-button
            type="warning"
            size="large"
            :icon="VideoPause"
            @click="pauseTimer"
          >
            暂停
          </el-button>
          <el-button
            type="danger"
            size="large"
            :icon="CircleClose"
            @click="showInterruptDialog"
          >
            中断
          </el-button>
        </template>
      </div>

      <!-- 关联待办选择 -->
      <div class="todo-select-section" v-if="!isRunning">
        <el-divider>关联待办（可选）</el-divider>
        <el-select
          v-model="selectedTodoId"
          placeholder="选择要专注的待办事项"
          clearable
          style="width: 100%"
          filterable
        >
          <el-option
            v-for="todo in incompleteTodos"
            :key="todo.id"
            :label="todo.title"
            :value="todo.id"
          />
        </el-select>
        <el-input
          v-if="!selectedTodoId"
          v-model="pomodoroName"
          placeholder="给这个番茄钟起个名字（可选）"
          style="margin-top: 12px"
          maxlength="50"
          show-word-limit
        />
      </div>

      <div v-else class="active-todo-info">
        <el-divider></el-divider>
        <div v-if="currentPomodoro?.todoTitle" class="linked-todo">
          <el-icon><Link /></el-icon>
          <span>专注待办: {{ currentPomodoro.todoTitle }}</span>
        </div>
        <div v-else-if="currentPomodoro?.name" class="linked-todo">
          <el-icon><Timer /></el-icon>
          <span>{{ currentPomodoro.name }}</span>
        </div>
        <div v-else class="linked-todo">
          <el-icon><Timer /></el-icon>
          <span>自由番茄钟</span>
        </div>
      </div>
    </div>

    <!-- 今日统计 -->
    <div class="stats-card">
      <h3>今日专注</h3>
      <div class="stats-grid">
        <div class="stat-item">
          <div class="stat-value">{{ todayStats.todayCount || 0 }}</div>
          <div class="stat-label">完成番茄钟</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ formatDuration(todayStats.todayTotalMinutes || 0) }}</div>
          <div class="stat-label">总专注时长</div>
        </div>
      </div>
    </div>

    <!-- 历史记录 -->
    <div class="history-card">
      <div class="history-header">
        <h3>历史记录</h3>
        <el-button type="primary" text @click="showHistoryPage">
          查看全部
          <el-icon class="el-icon--right"><ArrowRight /></el-icon>
        </el-button>
      </div>
      <div v-if="recentHistory.length > 0" class="history-list">
        <div
          v-for="item in recentHistory"
          :key="item.id"
          class="history-item"
          :class="item.status.toLowerCase()"
        >
          <div class="history-icon">
            <el-icon v-if="item.status === 'COMPLETED'" color="#67C23A"><CircleCheck /></el-icon>
            <el-icon v-else-if="item.status === 'INTERRUPTED'" color="#F56C6C"><CircleClose /></el-icon>
            <el-icon v-else color="#909399"><Timer /></el-icon>
          </div>
          <div class="history-info">
            <div class="history-title">{{ item.todoTitle || item.name || '自由番茄钟' }}</div>
            <div class="history-meta">
              <span>{{ formatDate(item.startTime) }}</span>
              <span class="separator">·</span>
              <span>{{ item.actualDuration || item.plannedDuration }}分钟</span>
            </div>
          </div>
          <el-tag
            :type="item.status === 'COMPLETED' ? 'success' : item.status === 'INTERRUPTED' ? 'danger' : 'info'"
            size="small"
          >
            {{ item.status === 'COMPLETED' ? '已完成' : item.status === 'INTERRUPTED' ? '已中断' : '进行中' }}
          </el-tag>
        </div>
      </div>
      <el-empty v-else description="暂无历史记录" :image-size="80" />
    </div>

    <!-- 中断对话框 -->
    <el-dialog
      v-model="interruptDialogVisible"
      title="中断番茄钟"
      width="400px"
    >
      <p style="margin-bottom: 16px;">确定要中断当前的番茄钟吗？</p>
      <el-input
        v-model="interruptReason"
        type="textarea"
        :rows="3"
        placeholder="请输入中断原因（可选）"
        maxlength="200"
        show-word-limit
      />
      <template #footer>
        <el-button @click="interruptDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="interruptTimer">确认中断</el-button>
      </template>
    </el-dialog>

    <!-- 完成提示音（使用 Audio 元素） -->
    <audio ref="completeAudio" preload="auto">
      <source src="data:audio/wav;base64,UklGRnoGAABXQVZFZm10IBAAAAABAAEAQB8AAEAfAAABAAgAZGF0YQoGAACBhYqFbF1fdJivrJBhNjVgodDbq2EcBj+a2/LDciUFLIHO8tiJNwgZaLvt559NEAxQp+PwtmMcBjiR1/LMeSwFJHfH8N2QQAoUXrTp66hVFApGn+DyvmwhBTGH0fPTgjMGHm7A7+OZURE" type="audio/wav">
    </audio>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  VideoPlay,
  VideoPause,
  CircleClose,
  CircleCheck,
  Timer,
  Link,
  ArrowRight
} from '@element-plus/icons-vue'
import {
  startPomodoro,
  completePomodoro,
  interruptPomodoro,
  getRunningPomodoro,
  getPomodoroHistory,
  getTodayPomodoroStats
} from '@/api/pomodoro'
import { getUserSettings } from '@/api/settings'
import { useTodoStore } from '@/stores/todo'
import dayjs from 'dayjs'

const router = useRouter()
const todoStore = useTodoStore()

// 计时器状态
const timerMode = ref('work')
const isRunning = ref(false)
const isPaused = ref(false)
const remainingSeconds = ref(25 * 60)
const timerInterval = ref(null)
const currentPomodoro = ref(null)

// 设置
const workDuration = ref(25)
const breakDuration = ref(5)

// 关联待办
const selectedTodoId = ref('')
const pomodoroName = ref('')
const incompleteTodos = ref([])

// 统计数据
const todayStats = ref({})
const recentHistory = ref([])

// 中断对话框
const interruptDialogVisible = ref(false)
const interruptReason = ref('')

// 计算属性
const formattedTime = computed(() => {
  const minutes = Math.floor(remainingSeconds.value / 60)
  const seconds = remainingSeconds.value % 60
  return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
})

const statusText = computed(() => {
  if (isRunning.value) {
    return timerMode.value === 'work' ? '专注中...' : '休息中...'
  }
  return isPaused.value ? '已暂停' : '准备开始'
})

// 监听模式切换
watch(timerMode, (newMode) => {
  if (!isRunning.value && !isPaused.value) {
    remainingSeconds.value = (newMode === 'work' ? workDuration.value : breakDuration.value) * 60
  }
})

// 初始化
onMounted(async () => {
  await loadSettings()
  await loadIncompleteTodos()
  await checkRunningPomodoro()
  await loadStats()
  await loadRecentHistory()
})

onUnmounted(() => {
  clearInterval(timerInterval.value)
})

// 加载用户设置
const loadSettings = async () => {
  try {
    const res = await getUserSettings()
    workDuration.value = res.data.pomodoroWorkDuration || 25
    breakDuration.value = res.data.pomodoroBreakDuration || 5
    if (!isRunning.value && !isPaused.value) {
      remainingSeconds.value = (timerMode.value === 'work' ? workDuration.value : breakDuration.value) * 60
    }
  } catch (e) {
    console.error('加载设置失败:', e)
  }
}

// 加载未完成待办
const loadIncompleteTodos = async () => {
  try {
    await todoStore.fetchTodos({ status: 'INCOMPLETE', page: 0, size: 100 })
    incompleteTodos.value = todoStore.todos || []
  } catch (e) {
    console.error('加载待办失败:', e)
  }
}

// 检查是否有正在运行的番茄钟
const checkRunningPomodoro = async () => {
  try {
    const res = await getRunningPomodoro()
    if (res.data) {
      currentPomodoro.value = res.data
      timerMode.value = res.data.type?.toLowerCase() || 'work'

      // 计算剩余时间
      const startTime = dayjs(res.data.startTime)
      const now = dayjs()
      const elapsedSeconds = now.diff(startTime, 'second')
      const totalSeconds = res.data.plannedDuration * 60
      remainingSeconds.value = Math.max(0, totalSeconds - elapsedSeconds)

      isRunning.value = true
      startTimerInterval()
    }
  } catch (e) {
    console.error('检查运行中番茄钟失败:', e)
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const res = await getTodayPomodoroStats()
    todayStats.value = res.data
  } catch (e) {
    console.error('加载统计失败:', e)
  }
}

// 加载最近历史记录
const loadRecentHistory = async () => {
  try {
    const res = await getPomodoroHistory({ page: 0, size: 5 })
    recentHistory.value = res.data.list || []
  } catch (e) {
    console.error('加载历史记录失败:', e)
  }
}

// 开始计时器
const startTimer = async () => {
  try {
    const request = {
      todoId: selectedTodoId.value || null,
      name: selectedTodoId.value ? null : (pomodoroName.value || null),
      plannedDuration: timerMode.value === 'work' ? workDuration.value : breakDuration.value,
      type: timerMode.value.toUpperCase()
    }

    const res = await startPomodoro(request)
    currentPomodoro.value = res.data
    isRunning.value = true
    isPaused.value = false

    remainingSeconds.value = request.plannedDuration * 60
    startTimerInterval()

    ElMessage.success('番茄钟已开始')
  } catch (e) {
    ElMessage.error(e.message || '启动番茄钟失败')
  }
}

// 暂停计时器（前端暂停，后端继续计时）
const pauseTimer = () => {
  isPaused.value = !isPaused.value
  if (isPaused.value) {
    clearInterval(timerInterval.value)
    ElMessage.info('计时已暂停（页面显示暂停，实际时间继续）')
  } else {
    startTimerInterval()
    ElMessage.success('计时继续')
  }
}

// 启动计时器间隔
const startTimerInterval = () => {
  clearInterval(timerInterval.value)
  timerInterval.value = setInterval(() => {
    if (remainingSeconds.value > 0) {
      remainingSeconds.value--
    } else {
      // 时间到，自动完成
      completeTimer()
    }
  }, 1000)
}

// 完成计时器
const completeTimer = async () => {
  clearInterval(timerInterval.value)

  if (currentPomodoro.value) {
    try {
      await completePomodoro(currentPomodoro.value.id)
      playCompleteSound()
      ElMessage.success('番茄钟已完成！')

      // 重置状态
      resetTimer()

      // 刷新数据
      await loadStats()
      await loadRecentHistory()

      // 询问是否开始休息
      if (timerMode.value === 'work') {
        ElMessageBox.confirm('番茄钟完成！是否开始休息？', '提示', {
          confirmButtonText: '开始休息',
          cancelButtonText: '继续工作',
          type: 'success'
        }).then(() => {
          timerMode.value = 'break'
          startTimer()
        }).catch(() => {})
      }
    } catch (e) {
      ElMessage.error(e.message || '完成番茄钟失败')
    }
  }
}

// 显示中断对话框
const showInterruptDialog = () => {
  interruptDialogVisible.value = true
  interruptReason.value = ''
}

// 中断计时器
const interruptTimer = async () => {
  if (!currentPomodoro.value) return

  try {
    await interruptPomodoro(currentPomodoro.value.id, interruptReason.value)
    clearInterval(timerInterval.value)
    interruptDialogVisible.value = false
    ElMessage.warning('番茄钟已中断')

    resetTimer()
    await loadStats()
    await loadRecentHistory()
  } catch (e) {
    ElMessage.error(e.message || '中断番茄钟失败')
  }
}

// 重置计时器
const resetTimer = () => {
  isRunning.value = false
  isPaused.value = false
  currentPomodoro.value = null
  remainingSeconds.value = (timerMode.value === 'work' ? workDuration.value : breakDuration.value) * 60
  selectedTodoId.value = ''
  pomodoroName.value = ''
}

// 播放完成提示音
const playCompleteSound = () => {
  try {
    const audio = new Audio()
    audio.src = 'data:audio/wav;base64,UklGRnoGAABXQVZFZm10IBAAAAABAAEAQB8AAEAfAAABAAgAZGF0YQoGAACBhYqFbF1fdJivrJBhNjVgodDbq2EcBj+a2/LDciUFLIHO8tiJNwgZaLvt559NEAxQp+PwtmMcBjiR1/LMeSwFJHfH8N2QQAoUXrTp66hVFApGn+DyvmwhBTGH0fPTgjMGHm7A7+OZURE'
    audio.play().catch(() => {})
  } catch (e) {}
}

// 显示历史记录页面
const showHistoryPage = () => {
  router.push('/pomodoro-history')
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('MM-DD HH:mm')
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
.pomodoro-page {
  max-width: 600px;
  margin: 0 auto;
}

.timer-card {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  text-align: center;
  margin-bottom: 20px;
}

.timer-header {
  margin-bottom: 24px;
}

.timer-display {
  margin: 32px 0;
}

.timer-circle {
  width: 220px;
  height: 220px;
  border-radius: 50%;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border: 8px solid transparent;
  transition: all 0.3s ease;

  &.work-mode {
    background: linear-gradient(135deg, #fff5f5 0%, #ffe4e4 100%);
    border-color: #ffccc7;
  }

  &.break-mode {
    background: linear-gradient(135deg, #f6ffed 0%, #d9f7be 100%);
    border-color: #b7eb8f;
  }

  .timer-time {
    font-size: 56px;
    font-weight: 700;
    color: #303133;
    font-variant-numeric: tabular-nums;
    line-height: 1;
  }

  .timer-status {
    margin-top: 8px;
    font-size: 14px;
    color: #909399;
  }
}

.timer-controls {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 24px;

  .el-button {
    min-width: 120px;
    height: 48px;
    font-size: 16px;
  }
}

.todo-select-section {
  text-align: left;

  .el-divider {
    margin: 24px 0 16px;
  }
}

.active-todo-info {
  .linked-todo {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    color: #606266;
    font-size: 14px;

    .el-icon {
      color: #409eff;
    }
  }
}

.stats-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;

  h3 {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 16px;
  }

  .stats-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;

    .stat-item {
      text-align: center;
      padding: 16px;
      background: #f5f7fa;
      border-radius: 10px;

      .stat-value {
        font-size: 28px;
        font-weight: 700;
        color: #409eff;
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

.history-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

  .history-header {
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

  .history-list {
    .history-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 14px;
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

      .history-icon {
        width: 36px;
        height: 36px;
        border-radius: 50%;
        background: #fff;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
      }

      .history-info {
        flex: 1;
        min-width: 0;

        .history-title {
          font-size: 14px;
          color: #303133;
          margin-bottom: 4px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .history-meta {
          font-size: 12px;
          color: #909399;

          .separator {
            margin: 0 4px;
          }
        }
      }
    }
  }
}

/* 移动端适配 */
@media (max-width: 768px) {
  .timer-card {
    padding: 24px 20px;
  }

  .timer-circle {
    width: 180px;
    height: 180px;

    .timer-time {
      font-size: 44px;
    }
  }

  .timer-controls {
    .el-button {
      min-width: 100px;
      height: 44px;
      font-size: 14px;
    }
  }

  .stats-card {
    padding: 20px;

    .stats-grid {
      .stat-item {
        padding: 12px;

        .stat-value {
          font-size: 24px;
        }
      }
    }
  }

  .history-card {
    padding: 20px;
  }
}

@media (max-width: 480px) {
  .timer-circle {
    width: 160px;
    height: 160px;

    .timer-time {
      font-size: 38px;
    }
  }

  .timer-controls {
    gap: 12px;

    .el-button {
      min-width: 90px;
      height: 40px;
      font-size: 13px;
    }
  }
}
</style>
