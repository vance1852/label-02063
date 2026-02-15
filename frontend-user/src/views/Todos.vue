<template>
  <div class="todos-page">
    <!-- 工具栏 -->
    <div class="toolbar card">
      <div class="toolbar-left">
        <el-button type="primary" :icon="Plus" @click="openDialog()" class="add-btn">
          <span class="btn-text">新增待办</span>
        </el-button>
        <el-button :icon="Refresh" @click="fetchData" class="refresh-btn" />
      </div>
      
      <div class="toolbar-right">
        <!-- 移动端筛选按钮 -->
        <el-button class="filter-toggle" :icon="Filter" @click="showFilters = !showFilters">
          筛选
          <el-badge v-if="activeFilterCount" :value="activeFilterCount" class="filter-badge" />
        </el-button>
        
        <!-- 筛选器 -->
        <div class="filters" :class="{ show: showFilters }">
          <el-select v-model="filters.status" placeholder="状态" clearable @change="fetchData">
            <el-option label="未完成" value="INCOMPLETE" />
            <el-option label="未开始" value="NOT_STARTED" />
            <el-option label="进行中" value="IN_PROGRESS" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
          
          <el-select v-model="filters.priority" placeholder="优先级" clearable @change="fetchData">
            <el-option label="高" value="HIGH" />
            <el-option label="中" value="MEDIUM" />
            <el-option label="低" value="LOW" />
          </el-select>
          
          <el-select v-model="filters.tagId" placeholder="标签" clearable @change="fetchData">
            <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
          </el-select>
          
          <el-select v-model="filters.sortBy" placeholder="排序" @change="fetchData">
            <el-option label="创建时间" value="createdAt" />
            <el-option label="优先级" value="priority" />
            <el-option label="截止日期" value="dueDate" />
          </el-select>
        </div>
      </div>
    </div>
    
    <!-- 待办列表 -->
    <div class="todo-list">
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" :size="32"><Loading /></el-icon>
      </div>
      
      <template v-else-if="todos.length">
        <TodoItem 
          v-for="todo in todos" 
          :key="todo.id" 
          :todo="todo"
          @edit="openDialog(todo)"
          @status-change="handleStatusChange"
          @delete="handleDelete"
          @history="openHistory"
        />
      </template>
      
      <el-empty v-else description="暂无待办事项">
        <el-button type="primary" @click="openDialog()">创建第一个待办</el-button>
      </el-empty>
    </div>
    
    <!-- 分页 -->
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
    
    <!-- 移动端浮动添加按钮 -->
    <div class="fab-add" @click="openDialog()">
      <el-icon :size="24"><Plus /></el-icon>
    </div>
    
    <!-- 新增/编辑弹窗 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="editingTodo ? '编辑待办' : '新增待办'"
      :width="dialogWidth"
      :fullscreen="isMobile"
      destroy-on-close
      class="todo-dialog"
    >
      <el-form ref="formRef" :model="form" :rules="rules" :label-position="isMobile ? 'top' : 'right'" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入待办标题" maxlength="200" />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" maxlength="2000" />
        </el-form-item>
        
        <el-form-item label="优先级" prop="priority">
          <el-radio-group v-model="form.priority" class="priority-group">
            <el-radio value="HIGH">
              <span class="priority-high">高</span>
            </el-radio>
            <el-radio value="MEDIUM">
              <span class="priority-medium">中</span>
            </el-radio>
            <el-radio value="LOW">
              <span class="priority-low">低</span>
            </el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="截止日期">
          <el-date-picker v-model="form.dueDate" type="date" placeholder="选择截止日期" value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        
        <el-form-item label="标签">
          <div class="tag-select-wrapper">
            <el-select v-model="form.tagIds" multiple placeholder="选择标签" style="flex: 1;">
              <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id">
                <span :style="{ color: tag.color }">{{ tag.name }}</span>
              </el-option>
            </el-select>
            <el-button type="primary" link @click="showTagManager = true">管理</el-button>
          </div>
        </el-form-item>
        
        <el-form-item label="重复">
          <el-select v-model="form.repeatType" style="width: 100%;">
            <el-option label="不重复" value="NONE" />
            <el-option label="每日重复" value="DAILY" />
            <el-option label="每周重复" value="WEEKLY" />
            <el-option label="每月重复" value="MONTHLY" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 标签管理弹窗 -->
    <el-dialog v-model="showTagManager" title="标签管理" :width="isMobile ? '90%' : '500px'">
      <div class="tag-manager">
        <div class="tag-form">
          <el-input v-model="newTagName" placeholder="标签名称" />
          <el-color-picker v-model="newTagColor" />
          <el-button type="primary" @click="handleAddTag" :loading="addingTag">添加</el-button>
        </div>
        
        <div class="tag-list">
          <div v-for="tag in tags" :key="tag.id" class="tag-item">
            <el-tag :color="tag.color" effect="dark">{{ tag.name }}</el-tag>
            <el-button type="danger" link @click="handleDeleteTag(tag.id)">删除</el-button>
          </div>
        </div>
      </div>
    </el-dialog>
    
    <!-- 历史记录弹窗 -->
    <el-drawer v-model="showHistory" title="状态变更历史" :size="isMobile ? '100%' : '400px'">
      <div v-if="historyLoading" class="history-loading">
        <el-icon class="is-loading" :size="24"><Loading /></el-icon>
      </div>
      <div v-else-if="historyList.length === 0" class="history-empty">
        <el-empty description="暂无历史记录" />
      </div>
      <el-timeline v-else>
        <el-timeline-item
          v-for="(item, index) in historyList"
          :key="index"
          :timestamp="formatDateTime(item.changedAt)"
          placement="top"
        >
          <div class="history-item">
            <span class="history-field">{{ getFieldLabel(item.field) }}</span>
            <div class="history-change">
              <el-tag size="small" type="info">{{ getStatusLabel(item.oldValue) }}</el-tag>
              <span class="arrow">→</span>
              <el-tag size="small" type="success">{{ getStatusLabel(item.newValue) }}</el-tag>
            </div>
          </div>
        </el-timeline-item>
      </el-timeline>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Filter, Loading } from '@element-plus/icons-vue'
import TodoItem from '@/components/TodoItem.vue'
import { useTagStore } from '@/stores/tag'
import * as todoApi from '@/api/todo'
import * as tagApi from '@/api/tag'

const tagStore = useTagStore()

const todos = ref([])
const tags = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(20)
const loading = ref(false)
const dialogVisible = ref(false)
const editingTodo = ref(null)
const submitting = ref(false)
const showTagManager = ref(false)
const showFilters = ref(false)
const newTagName = ref('')
const newTagColor = ref('#409EFF')
const addingTag = ref(false)
const windowWidth = ref(window.innerWidth)
const showHistory = ref(false)
const historyList = ref([])
const historyLoading = ref(false)
const historyTodoId = ref(null)

const filters = reactive({
  status: 'INCOMPLETE',  // 默认显示未完成待办（未开始+进行中）
  priority: '',
  tagId: '',
  sortBy: 'createdAt'
})

const form = reactive({
  title: '',
  description: '',
  priority: 'MEDIUM',
  dueDate: null,
  tagIds: [],
  repeatType: 'NONE'
})

const formRef = ref()

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

// 响应式计算
const isMobile = computed(() => windowWidth.value < 768)
const dialogWidth = computed(() => {
  if (windowWidth.value < 480) return '100%'
  if (windowWidth.value < 768) return '90%'
  return '600px'
})
const paginationLayout = computed(() => {
  if (windowWidth.value < 480) return 'prev, pager, next'
  if (windowWidth.value < 768) return 'total, prev, pager, next'
  return 'total, sizes, prev, pager, next'
})
const activeFilterCount = computed(() => {
  let count = 0
  if (filters.status) count++
  if (filters.priority) count++
  if (filters.tagId) count++
  return count
})

const handleResize = () => {
  windowWidth.value = window.innerWidth
  if (windowWidth.value >= 768) showFilters.value = false
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await todoApi.getTodos({
      page: page.value - 1,
      size: size.value,
      ...filters
    })
    // API返回 {code, message, data}，data 是 {records, total, page, size, totalPages}
    if (res && res.data) {
      todos.value = res.data.records || []
      total.value = res.data.total || 0
    } else {
      todos.value = []
      total.value = 0
    }
  } catch (err) {
    console.error('Fetch todos error:', err)
    todos.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const fetchTags = async () => {
  try {
    const res = await tagApi.getTags()
    tags.value = res.data || []
    // 同时更新 tagStore，供 TodoItem 使用
    tagStore.tags = res.data || []
  } catch (err) {
    console.error('Fetch tags error:', err)
    tags.value = []
  }
}

const openDialog = (todo = null) => {
  editingTodo.value = todo
  if (todo) {
    Object.assign(form, {
      title: todo.title,
      description: todo.description,
      priority: todo.priority,
      dueDate: todo.dueDate,
      tagIds: todo.tagIds || [],
      repeatType: todo.repeatType || 'NONE'
    })
  } else {
    Object.assign(form, {
      title: '',
      description: '',
      priority: 'MEDIUM',
      dueDate: null,
      tagIds: [],
      repeatType: 'NONE'
    })
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  
  try {
    if (editingTodo.value) {
      await todoApi.updateTodo(editingTodo.value.id, form)
      ElMessage.success('更新成功')
    } else {
      await todoApi.createTodo(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchData()
  } finally {
    submitting.value = false
  }
}

const handleStatusChange = async (id, status) => {
  await todoApi.updateTodoStatus(id, status)
  ElMessage.success('状态更新成功')
  fetchData()
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定要删除该待办吗？删除后将移入回收站', '提示', { type: 'warning' })
  await todoApi.deleteTodo(id)
  ElMessage.success('删除成功')
  fetchData()
}

const handleAddTag = async () => {
  if (!newTagName.value.trim()) {
    ElMessage.warning('请输入标签名称')
    return
  }
  addingTag.value = true
  try {
    await tagApi.createTag({ name: newTagName.value, color: newTagColor.value })
    ElMessage.success('添加成功')
    newTagName.value = ''
    fetchTags()
  } finally {
    addingTag.value = false
  }
}

const handleDeleteTag = async (id) => {
  await ElMessageBox.confirm('确定要删除该标签吗？', '提示', { type: 'warning' })
  await tagApi.deleteTag(id)
  ElMessage.success('删除成功')
  fetchTags()
}

// 查看历史记录
const openHistory = async (todoId) => {
  historyTodoId.value = todoId
  showHistory.value = true
  historyLoading.value = true
  try {
    const res = await todoApi.getTodoHistory(todoId)
    historyList.value = res.data || []
  } catch (err) {
    console.error('Fetch history error:', err)
    historyList.value = []
  } finally {
    historyLoading.value = false
  }
}

const formatDateTime = (dt) => {
  if (!dt) return ''
  const d = new Date(dt)
  return d.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

const getFieldLabel = (field) => {
  const labels = { status: '状态', priority: '优先级', title: '标题', description: '描述' }
  return labels[field] || field
}

const getStatusLabel = (status) => {
  const labels = { NOT_STARTED: '未开始', IN_PROGRESS: '进行中', COMPLETED: '已完成', CANCELLED: '已取消', HIGH: '高', MEDIUM: '中', LOW: '低' }
  return labels[status] || status || '-'
}

// 快捷键处理
const handleKeydown = (e) => {
  // Enter 键打开新增弹窗（非输入框状态）
  if (e.key === 'Enter' && !dialogVisible.value && !showTagManager.value) {
    const activeEl = document.activeElement
    const isInput = activeEl.tagName === 'INPUT' || activeEl.tagName === 'TEXTAREA' || activeEl.isContentEditable
    if (!isInput) {
      e.preventDefault()
      openDialog()
    }
  }
  
  // Ctrl+S 保存（在弹窗打开时）
  if (e.ctrlKey && e.key === 's') {
    e.preventDefault()
    if (dialogVisible.value) {
      handleSubmit()
    }
  }
  
  // Ctrl+N 新增待办
  if (e.ctrlKey && e.key === 'n' && !dialogVisible.value) {
    e.preventDefault()
    openDialog()
  }
  
  // Ctrl+D 删除选中的待办（如果有选中的话，这里删除列表第一个未完成的）
  if (e.ctrlKey && e.key === 'd' && !dialogVisible.value) {
    e.preventDefault()
    const firstTodo = todos.value.find(t => t.status !== 'COMPLETED')
    if (firstTodo) {
      handleDelete(firstTodo.id)
    }
  }
  
  // Esc 关闭弹窗
  if (e.key === 'Escape') {
    if (showTagManager.value) {
      showTagManager.value = false
    } else if (dialogVisible.value) {
      dialogVisible.value = false
    }
  }
}

onMounted(() => {
  fetchData()
  fetchTags()
  window.addEventListener('resize', handleResize)
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  window.removeEventListener('keydown', handleKeydown)
})
</script>

<style lang="scss" scoped>
.todos-page {
  max-width: 1200px;
  margin: 0 auto;
  padding-bottom: 80px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  
  .toolbar-left {
    display: flex;
    gap: 8px;
  }
  
  .toolbar-right {
    display: flex;
    gap: 12px;
    align-items: center;
    flex-wrap: wrap;
  }
  
  .filter-toggle {
    display: none;
  }
  
  .filters {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
    
    .el-select {
      width: 120px;
    }
  }
}

.todo-list {
  margin-top: 20px;
  min-height: 300px;
}

.loading-container {
  display: flex;
  justify-content: center;
  padding: 60px 0;
  color: #409EFF;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.fab-add {
  display: none;
  position: fixed;
  right: 20px;
  bottom: 20px;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: white;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.4);
  cursor: pointer;
  z-index: 100;
  transition: transform 0.2s, box-shadow 0.2s;
  
  &:hover {
    transform: scale(1.1);
    box-shadow: 0 6px 20px rgba(64, 158, 255, 0.5);
  }
  
  &:active {
    transform: scale(0.95);
  }
}

.tag-manager {
  .tag-form {
    display: flex;
    gap: 12px;
    align-items: center;
    margin-bottom: 20px;
    
    .el-input {
      flex: 1;
    }
  }
  
  .tag-list {
    .tag-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 10px 0;
      border-bottom: 1px solid #ebeef5;
      
      &:last-child {
        border-bottom: none;
      }
    }
  }
}

.tag-select-wrapper {
  display: flex;
  gap: 8px;
  width: 100%;
  align-items: center;
}

.priority-group {
  display: flex;
  gap: 16px;
}

.priority-high { color: #f56c6c; font-weight: 500; }
.priority-medium { color: #e6a23c; font-weight: 500; }
.priority-low { color: #67c23a; font-weight: 500; }

/* 平板适配 */
@media (max-width: 768px) {
  .toolbar {
    .toolbar-left {
      .add-btn {
        padding: 8px 12px;
        
        .btn-text {
          display: none;
        }
        
        :deep(.el-icon) {
          margin: 0 !important;
        }
        
        :deep(span) {
          margin-left: 0 !important;
        }
      }
    }
    
    .filter-toggle {
      display: flex;
      position: relative;
      
      .filter-badge {
        position: absolute;
        top: -8px;
        right: -8px;
      }
    }
    
    .filters {
      display: none;
      position: absolute;
      top: 100%;
      left: 0;
      right: 0;
      background: white;
      padding: 16px;
      border-radius: 0 0 12px 12px;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      z-index: 10;
      flex-direction: column;
      
      &.show {
        display: flex;
      }
      
      .el-select {
        width: 100%;
      }
    }
  }
  
  .toolbar.card {
    position: relative;
  }
  
  .fab-add {
    display: flex;
  }
  
  .pagination {
    :deep(.el-pagination) {
      flex-wrap: wrap;
      justify-content: center;
    }
  }
}

/* 手机适配 */
@media (max-width: 480px) {
  .todos-page {
    padding: 0 4px;
    padding-bottom: 80px;
  }
  
  .toolbar {
    padding: 12px;
    
    .toolbar-left {
      .refresh-btn {
        display: none;
      }
    }
  }
  
  .todo-list {
    margin-top: 12px;
  }
}

/* 历史记录样式 */
.history-loading {
  display: flex;
  justify-content: center;
  padding: 40px 0;
  color: #409EFF;
}

.history-empty {
  padding: 40px 0;
}

.history-item {
  .history-field {
    font-size: 13px;
    color: #909399;
    margin-bottom: 6px;
    display: block;
  }
  
  .history-change {
    display: flex;
    align-items: center;
    gap: 8px;
    
    .arrow {
      color: #909399;
    }
  }
}
</style>
