<template>
  <el-dialog
    v-model="visible"
    title="待办提醒"
    width="400px"
    :close-on-click-modal="false"
  >
    <div class="reminder-content">
      <el-alert type="warning" :closable="false" show-icon>
        以下待办即将到期，请及时处理！
      </el-alert>
      
      <div class="reminder-list">
        <div
          v-for="todo in dueSoonTodos"
          :key="todo.id"
          class="reminder-item"
        >
          <div class="item-title">{{ todo.title }}</div>
          <div class="item-due">截止日期: {{ todo.dueDate }}</div>
        </div>
      </div>
    </div>
    
    <template #footer>
      <el-button @click="visible = false">稍后提醒</el-button>
      <el-button type="primary" @click="goToTodos">查看待办</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { getDueSoon } from '@/api/todo'

const router = useRouter()
const visible = ref(false)
const dueSoonTodos = ref([])
let checkInterval = null

// 检查即将到期的待办
const checkDueSoon = async () => {
  try {
    const res = await getDueSoon()
    if (res.data && res.data.length > 0) {
      dueSoonTodos.value = res.data
      visible.value = true
    }
  } catch (error) {
    console.error('检查待办提醒失败', error)
  }
}

// 跳转到待办页面
const goToTodos = () => {
  visible.value = false
  router.push('/todos')
}

onMounted(() => {
  // 延迟5秒后首次检查
  setTimeout(checkDueSoon, 5000)
  
  // 每30分钟检查一次
  checkInterval = setInterval(checkDueSoon, 30 * 60 * 1000)
})

onUnmounted(() => {
  if (checkInterval) {
    clearInterval(checkInterval)
  }
})
</script>

<style lang="scss" scoped>
.reminder-content {
  .reminder-list {
    margin-top: 16px;
    max-height: 300px;
    overflow-y: auto;
    
    .reminder-item {
      padding: 12px;
      background: #fdf6ec;
      border-radius: 8px;
      margin-bottom: 8px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .item-title {
        font-size: 14px;
        color: #303133;
        margin-bottom: 4px;
      }
      
      .item-due {
        font-size: 12px;
        color: #E6A23C;
      }
    }
  }
}
</style>
