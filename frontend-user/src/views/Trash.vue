<template>
  <div class="trash-page">
    <div class="toolbar card">
      <div class="toolbar-left">
        <h3>回收站</h3>
        <span class="tip">删除的待办将在7天后自动清除</span>
      </div>
      <div class="toolbar-right">
        <el-button type="primary" :icon="RefreshRight" @click="handleRestoreAll" :disabled="!todos.length" class="restore-all-btn">
          <span class="btn-text">全部恢复</span>
        </el-button>
        <el-button type="danger" :icon="Delete" @click="handleClearAll" :disabled="!todos.length" class="clear-btn">
          <span class="btn-text">清空回收站</span>
        </el-button>
      </div>
    </div>
    
    <div class="trash-list">
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" :size="32"><Loading /></el-icon>
      </div>
      
      <template v-else-if="todos.length">
        <div v-for="todo in todos" :key="todo.id" class="trash-item card">
          <div class="item-content">
            <div class="item-title">{{ todo.title }}</div>
            <div class="item-meta">
              <span class="delete-time">
                <el-icon><Clock /></el-icon>
                {{ formatDate(todo.deletedAt) }}
              </span>
              <el-tag :type="priorityType(todo.priority)" size="small">
                {{ priorityLabel(todo.priority) }}
              </el-tag>
            </div>
          </div>
          <div class="item-actions">
            <el-button type="primary" size="small" @click="handleRestore(todo.id)">
              <el-icon><RefreshRight /></el-icon>
              <span class="action-text">恢复</span>
            </el-button>
            <el-button type="danger" size="small" @click="handlePermanentDelete(todo.id)">
              <el-icon><Delete /></el-icon>
              <span class="action-text">彻底删除</span>
            </el-button>
          </div>
        </div>
      </template>
      
      <el-empty v-else description="回收站为空">
        <template #image>
          <el-icon :size="64" color="#c0c4cc"><Delete /></el-icon>
        </template>
      </el-empty>
    </div>
    
    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        :layout="paginationLayout"
        :small="isMobile"
        @change="fetchData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Clock, RefreshRight, Loading } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { getTrash, restoreTodo, permanentDeleteTodo, clearTrash, restoreAllTrash } from '@/api/todo'

const todos = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(20)
const loading = ref(false)
const windowWidth = ref(window.innerWidth)

const isMobile = computed(() => windowWidth.value < 768)
const paginationLayout = computed(() => {
  if (windowWidth.value < 480) return 'prev, pager, next'
  if (windowWidth.value < 768) return 'total, prev, pager, next'
  return 'total, sizes, prev, pager, next'
})

const handleResize = () => { windowWidth.value = window.innerWidth }

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getTrash({ page: page.value - 1, size: size.value })
    todos.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleRestore = async (id) => {
  await restoreTodo(id)
  ElMessage.success('恢复成功')
  fetchData()
}

const handleRestoreAll = async () => {
  await ElMessageBox.confirm('确定要恢复回收站中的所有待办吗？', '提示', { type: 'info' })
  await restoreAllTrash()
  ElMessage.success('已全部恢复')
  fetchData()
}

const handlePermanentDelete = async (id) => {
  await ElMessageBox.confirm('彻底删除后将无法恢复，确定要删除吗？', '警告', { type: 'warning' })
  await permanentDeleteTodo(id)
  ElMessage.success('删除成功')
  fetchData()
}

const handleClearAll = async () => {
  await ElMessageBox.confirm('确定要清空回收站吗？此操作不可恢复！', '警告', { type: 'warning' })
  await clearTrash()
  ElMessage.success('回收站已清空')
  fetchData()
}

const formatDate = (dt) => dayjs(dt).format('YYYY-MM-DD HH:mm')
const priorityType = (priority) => ({ HIGH: 'danger', MEDIUM: 'warning', LOW: 'success' }[priority])
const priorityLabel = (priority) => ({ HIGH: '高', MEDIUM: '中', LOW: '低' }[priority])

onMounted(() => {
  fetchData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.trash-page {
  max-width: 1000px;
  margin: 0 auto;
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  
  .toolbar-left {
    display: flex;
    align-items: center;
    gap: 16px;
    flex-wrap: wrap;
    
    h3 {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      margin: 0;
    }
    
    .tip {
      font-size: 13px;
      color: #909399;
    }
  }
}

.trash-list {
  margin-top: 20px;
  min-height: 300px;
  
  .loading-container {
    display: flex;
    justify-content: center;
    padding: 60px 0;
    color: #409EFF;
  }
  
  .trash-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    transition: transform 0.2s, box-shadow 0.2s;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    }
    
    .item-content {
      flex: 1;
      min-width: 0;
      
      .item-title {
        font-size: 15px;
        font-weight: 500;
        color: #303133;
        margin-bottom: 8px;
        word-break: break-word;
      }
      
      .item-meta {
        display: flex;
        align-items: center;
        gap: 12px;
        flex-wrap: wrap;
        
        .delete-time {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 13px;
          color: #909399;
        }
      }
    }
    
    .item-actions {
      display: flex;
      gap: 8px;
      flex-shrink: 0;
      margin-left: 16px;
    }
  }
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 平板适配 */
@media (max-width: 768px) {
  .card { 
    padding: 16px;
    text-align: left;
  }
  
  .toolbar {
    .toolbar-left {
      flex-direction: column;
      align-items: flex-start;
      gap: 4px;
    }
    
    .clear-btn .btn-text { display: none; }
  }
  
  .trash-list .trash-item {
    flex-direction: column;
    align-items: flex-start !important;
    gap: 12px;
    text-align: left;
    
    .item-content {
      width: 100%;
      display: flex;
      flex-direction: column;
      align-items: flex-start !important;
      text-align: left;
      
      .item-title { 
        font-size: 15px;
        text-align: left !important;
        width: 100%;
      }
      
      .item-meta {
        margin-top: 8px;
        justify-content: flex-start !important;
        width: 100%;
      }
    }
    
    .item-actions {
      margin-left: 0;
      width: 100%;
      display: flex;
      gap: 10px;
      
      .el-button {
        flex: 1;
        justify-content: center;
      }
    }
  }
}

/* 手机适配 */
@media (max-width: 480px) {
  .card { padding: 12px; }
  
  .toolbar {
    .toolbar-left {
      h3 { font-size: 16px; }
      .tip { font-size: 12px; }
    }
  }
  
  .trash-list {
    margin-top: 12px;
    
    .trash-item {
      padding: 12px;
      margin-bottom: 10px;
      
      .item-content {
        .item-title { font-size: 14px; }
        
        .item-meta {
          .delete-time { font-size: 12px; }
        }
      }
      
      .item-actions {
        gap: 8px;
        
        .el-button {
          padding: 8px 0;
          font-size: 13px;
        }
      }
    }
  }
  
  .pagination {
    margin-top: 16px;
  }
  
  .trash-list .trash-item .item-actions .el-button {
    :deep(.el-icon) {
      margin-right: 4px;
    }
  }
}

/* 超小屏适配 */
@media (max-width: 360px) {
  .trash-list .trash-item {
    .item-actions {
      flex-direction: column;
      gap: 6px;
      
      .el-button {
        width: 100%;
      }
    }
  }
}
</style>
