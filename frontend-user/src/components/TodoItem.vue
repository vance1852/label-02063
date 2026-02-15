<template>
  <div
    class="todo-item"
    :class="{
      completed: todo.status === 'COMPLETED',
      overdue: isOverdue,
      'due-soon': isDueSoon,
      'high-priority': todo.priority === 'HIGH'
    }"
  >
    <!-- 优先级指示条 -->
    <div class="priority-indicator" :class="todo.priority?.toLowerCase()"></div>
    
    <!-- 复选框 -->
    <div class="todo-checkbox">
      <label class="custom-checkbox">
        <input 
          type="checkbox" 
          :checked="todo.status === 'COMPLETED'"
          @change="handleStatusToggle"
        />
        <span class="checkmark">
          <svg viewBox="0 0 24 24" fill="none">
            <path d="M5 12l5 5L20 7" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </span>
      </label>
    </div>
    
    <!-- 主要内容 -->
    <div class="todo-main" @click="$emit('edit', todo)">
      <div class="todo-header">
        <h3 class="todo-title">{{ todo.title }}</h3>
        <div class="todo-badges">
          <span v-if="todo.repeatType && todo.repeatType !== 'NONE'" class="badge badge-repeat">
            <svg viewBox="0 0 24 24" fill="none" width="12" height="12">
              <path d="M17 1l4 4-4 4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M3 11V9a4 4 0 0 1 4-4h14" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M7 23l-4-4 4-4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M21 13v2a4 4 0 0 1-4 4H3" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            {{ getRepeatLabel(todo.repeatType) }}
          </span>
        </div>
      </div>
      
      <p v-if="todo.description" class="todo-description">{{ todo.description }}</p>
      
      <div class="todo-meta">
        <!-- 优先级 -->
        <span class="meta-item priority" :class="todo.priority?.toLowerCase()">
          <svg viewBox="0 0 24 24" fill="none" width="14" height="14">
            <path d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z" fill="currentColor"/>
          </svg>
          {{ getPriorityLabel(todo.priority) }}
        </span>
        
        <!-- 状态 -->
        <span class="meta-item status" :class="todo.status?.toLowerCase()?.replace('_', '-')">
          {{ getStatusLabel(todo.status) }}
        </span>
        
        <!-- 截止日期 -->
        <span v-if="todo.dueDate" class="meta-item due-date" :class="{ overdue: isOverdue, 'due-soon': isDueSoon }">
          <svg viewBox="0 0 24 24" fill="none" width="14" height="14">
            <rect x="3" y="4" width="18" height="18" rx="2" stroke="currentColor" stroke-width="2"/>
            <path d="M16 2v4M8 2v4M3 10h18" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
          {{ formatDueDate(todo.dueDate) }}
        </span>
        
        <!-- 标签 -->
        <div class="tags-container" v-if="displayTags.length">
          <span
            v-for="tag in displayTags"
            :key="tag.id"
            class="custom-tag"
            :style="{ '--tag-color': tag.color }"
          >
            {{ tag.name }}
          </span>
        </div>
      </div>
    </div>
    
    <!-- 操作按钮 -->
    <div class="todo-actions">
      <div class="actions-desktop">
        <button class="action-btn" @click.stop="$emit('edit', todo)" title="编辑">
          <svg viewBox="0 0 24 24" fill="none" width="16" height="16">
            <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        
        <button class="action-btn" @click.stop="$emit('history', todo.id)" title="查看历史">
          <svg viewBox="0 0 24 24" fill="none" width="16" height="16">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <polyline points="14,2 14,8 20,8" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <line x1="8" y1="13" x2="16" y2="13" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            <line x1="8" y1="17" x2="12" y2="17" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
        </button>
        
        <el-dropdown trigger="click" @command="handleStatusChange">
          <button class="action-btn" title="更改状态">
            <svg viewBox="0 0 24 24" fill="none" width="16" height="16">
              <polyline points="17,1 21,5 17,9" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M3 11V9a4 4 0 0 1 4-4h14" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <polyline points="7,23 3,19 7,15" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M21 13v2a4 4 0 0 1-4 4H3" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item
                v-for="opt in statusOptions"
                :key="opt.value"
                :command="opt.value"
                :disabled="todo.status === opt.value"
              >
                <span class="status-option" :class="opt.value.toLowerCase().replace('_', '-')">
                  {{ opt.label }}
                </span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        
        <button class="action-btn delete" @click.stop="$emit('delete', todo.id)" title="删除">
          <svg viewBox="0 0 24 24" fill="none" width="16" height="16">
            <path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
      </div>
      
      <!-- 移动端更多按钮 -->
      <el-dropdown trigger="click" class="actions-mobile">
        <button class="action-btn more">
          <svg viewBox="0 0 24 24" fill="none" width="20" height="20">
            <circle cx="12" cy="12" r="1" fill="currentColor"/>
            <circle cx="12" cy="5" r="1" fill="currentColor"/>
            <circle cx="12" cy="19" r="1" fill="currentColor"/>
          </svg>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="$emit('edit', todo)">
              <el-icon><Edit /></el-icon> 编辑
            </el-dropdown-item>
            <el-dropdown-item @click="$emit('history', todo.id)">
              <el-icon><Clock /></el-icon> 查看历史
            </el-dropdown-item>
            <el-dropdown-item divided>
              <span class="dropdown-label">更改状态</span>
            </el-dropdown-item>
            <el-dropdown-item
              v-for="opt in statusOptions"
              :key="opt.value"
              @click="handleStatusChange(opt.value)"
              :disabled="todo.status === opt.value"
            >
              {{ opt.label }}
            </el-dropdown-item>
            <el-dropdown-item divided @click="$emit('delete', todo.id)">
              <el-icon color="#f56c6c"><Delete /></el-icon>
              <span style="color: #f56c6c;">删除</span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Edit, Delete, Clock } from '@element-plus/icons-vue'
import { useTodoStore } from '@/stores/todo'
import { useTagStore } from '@/stores/tag'
import dayjs from 'dayjs'

const props = defineProps({
  todo: { type: Object, required: true }
})

const emit = defineEmits(['status-change', 'edit', 'delete', 'history'])

const todoStore = useTodoStore()
const tagStore = useTagStore()
const statusOptions = todoStore.statusOptions

const isOverdue = computed(() => {
  if (!props.todo.dueDate || props.todo.status === 'COMPLETED') return false
  return new Date(props.todo.dueDate) < new Date(new Date().toDateString())
})

const isDueSoon = computed(() => {
  if (!props.todo.dueDate || props.todo.status === 'COMPLETED' || isOverdue.value) return false
  const dueDate = new Date(props.todo.dueDate)
  const tomorrow = new Date()
  tomorrow.setDate(tomorrow.getDate() + 1)
  return dueDate <= tomorrow
})

const displayTags = computed(() => tagStore.getTagsByIds(props.todo.tagIds || []))

const getStatusLabel = (status) => todoStore.getStatusLabel(status)
const getPriorityLabel = (priority) => todoStore.getPriorityLabel(priority)
const getRepeatLabel = (repeatType) => todoStore.repeatOptions.find(r => r.value === repeatType)?.label || repeatType

const formatDueDate = (date) => {
  const d = dayjs(date)
  const today = dayjs().startOf('day')
  const diff = d.diff(today, 'day')
  
  if (diff === 0) return '今天'
  if (diff === 1) return '明天'
  if (diff === -1) return '昨天'
  if (diff > 1 && diff <= 7) return `${diff}天后`
  if (diff < -1 && diff >= -7) return `${Math.abs(diff)}天前`
  return d.format('MM-DD')
}

const handleStatusToggle = (e) => {
  const newStatus = e.target.checked ? 'COMPLETED' : 'NOT_STARTED'
  emit('status-change', props.todo.id, newStatus)
}

const handleStatusChange = (status) => {
  emit('status-change', props.todo.id, status)
}
</script>

<style lang="scss" scoped>
.todo-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px 20px;
  background: white;
  border-radius: 12px;
  margin-bottom: 12px;
  position: relative;
  transition: all 0.25s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #f0f0f0;
  overflow: hidden;
  
  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    border-color: #e0e0e0;
    
    .actions-desktop {
      opacity: 1;
      transform: translateX(0);
    }
  }
  
  &.completed {
    background: #fafafa;
    
    .todo-title {
      text-decoration: line-through;
      color: #999;
    }
    
    .todo-description {
      color: #bbb;
    }
    
    .priority-indicator {
      opacity: 0.3;
    }
  }
  
  &.overdue:not(.completed) {
    border-left: 3px solid #f56c6c;
    background: linear-gradient(to right, rgba(245, 108, 108, 0.03), transparent);
  }
  
  &.due-soon:not(.completed):not(.overdue) {
    border-left: 3px solid #e6a23c;
    background: linear-gradient(to right, rgba(230, 162, 60, 0.03), transparent);
  }
  
  &.high-priority:not(.completed) {
    .priority-indicator {
      animation: pulse 2s infinite;
    }
  }
}

.priority-indicator {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  border-radius: 4px 0 0 4px;
  
  &.high { background: linear-gradient(180deg, #f56c6c, #e74c3c); }
  &.medium { background: linear-gradient(180deg, #e6a23c, #f39c12); }
  &.low { background: linear-gradient(180deg, #67c23a, #27ae60); }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.todo-checkbox {
  flex-shrink: 0;
  padding-top: 2px;
  
  .custom-checkbox {
    display: block;
    cursor: pointer;
    
    input {
      display: none;
      
      &:checked + .checkmark {
        background: linear-gradient(135deg, #67c23a, #27ae60);
        border-color: transparent;
        
        svg {
          opacity: 1;
          transform: scale(1);
        }
      }
    }
    
    .checkmark {
      width: 22px;
      height: 22px;
      border: 2px solid #dcdfe6;
      border-radius: 6px;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 0.2s ease;
      
      svg {
        color: white;
        opacity: 0;
        transform: scale(0.5);
        transition: all 0.2s ease;
      }
      
      &:hover {
        border-color: #67c23a;
      }
    }
  }
}

.todo-main {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}

.todo-header {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 6px;
}

.todo-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  line-height: 1.4;
  word-break: break-word;
}

.todo-badges {
  display: flex;
  gap: 6px;
  flex-shrink: 0;
  
  .badge {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 2px 8px;
    border-radius: 10px;
    font-size: 11px;
    font-weight: 500;
    
    &.badge-repeat {
      background: #ecf5ff;
      color: #409eff;
    }
  }
}

.todo-description {
  font-size: 13px;
  color: #909399;
  margin: 0 0 10px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.todo-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  
  .meta-item {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 4px 10px;
    border-radius: 6px;
    font-size: 12px;
    font-weight: 500;
    
    &.priority {
      &.high { background: #fef0f0; color: #f56c6c; }
      &.medium { background: #fdf6ec; color: #e6a23c; }
      &.low { background: #f0f9eb; color: #67c23a; }
    }
    
    &.status {
      &.not-started { background: #f4f4f5; color: #909399; }
      &.in-progress { background: #ecf5ff; color: #409eff; }
      &.completed { background: #f0f9eb; color: #67c23a; }
      &.cancelled { background: #f4f4f5; color: #909399; }
    }
    
    &.due-date {
      background: #f5f7fa;
      color: #606266;
      
      &.overdue { background: #fef0f0; color: #f56c6c; }
      &.due-soon { background: #fdf6ec; color: #e6a23c; }
    }
  }
  
  .tags-container {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
  }
  
  .custom-tag {
    padding: 3px 10px;
    border-radius: 12px;
    font-size: 11px;
    font-weight: 500;
    background: color-mix(in srgb, var(--tag-color) 15%, transparent);
    color: var(--tag-color);
    border: 1px solid color-mix(in srgb, var(--tag-color) 30%, transparent);
  }
}

.todo-actions {
  flex-shrink: 0;
  
  .actions-desktop {
    display: flex;
    gap: 4px;
    opacity: 0;
    transform: translateX(10px);
    transition: all 0.2s ease;
  }
  
  .actions-mobile {
    display: none;
  }
  
  .action-btn {
    width: 32px;
    height: 32px;
    border: none;
    border-radius: 8px;
    background: #f5f7fa;
    color: #606266;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.2s ease;
    
    &:hover {
      background: #ecf5ff;
      color: #409eff;
    }
    
    &.delete:hover {
      background: #fef0f0;
      color: #f56c6c;
    }
  }
}

.status-option {
  &.not-started { color: #909399; }
  &.in-progress { color: #409eff; }
  &.completed { color: #67c23a; }
  &.cancelled { color: #909399; }
}

.dropdown-label {
  font-size: 12px;
  color: #909399;
  font-weight: 500;
}

/* 响应式 */
@media (max-width: 768px) {
  .todo-item {
    padding: 14px 16px;
    gap: 12px;
  }
  
  .todo-title {
    font-size: 14px;
  }
  
  .todo-meta {
    gap: 6px;
    
    .meta-item {
      padding: 3px 8px;
      font-size: 11px;
    }
  }
  
  .todo-actions {
    .actions-desktop {
      display: none;
    }
    
    .actions-mobile {
      display: block;
    }
    
    .action-btn.more {
      width: 36px;
      height: 36px;
      background: transparent;
      
      &:hover {
        background: #f5f7fa;
      }
    }
  }
}

@media (max-width: 480px) {
  .todo-item {
    padding: 12px 14px;
  }
  
  .todo-checkbox .custom-checkbox .checkmark {
    width: 20px;
    height: 20px;
  }
  
  .todo-badges {
    display: none;
  }
  
  .todo-description {
    -webkit-line-clamp: 1;
  }
}
</style>
