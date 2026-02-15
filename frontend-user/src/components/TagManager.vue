<template>
  <el-dialog
    :model-value="modelValue"
    title="标签管理"
    width="500px"
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <div class="tag-manager">
      <!-- 添加标签 -->
      <div class="add-tag">
        <el-input
          v-model="newTagName"
          placeholder="输入标签名称"
          @keyup.enter="addTag"
        >
          <template #prepend>
            <el-color-picker v-model="newTagColor" size="small" />
          </template>
          <template #append>
            <el-button :loading="adding" @click="addTag">添加</el-button>
          </template>
        </el-input>
      </div>
      
      <!-- 标签列表 -->
      <div class="tag-list" v-loading="tagStore.loading">
        <div v-if="tagStore.tags.length === 0" class="empty-state">
          <el-empty description="暂无标签" :image-size="60" />
        </div>
        <div v-else>
          <div
            v-for="tag in tagStore.tags"
            :key="tag.id"
            class="tag-item"
          >
            <div class="tag-preview" :style="{ backgroundColor: tag.color }"></div>
            
            <template v-if="editingId === tag.id">
              <el-input
                v-model="editingName"
                size="small"
                style="flex: 1"
                @keyup.enter="saveEdit"
              />
              <el-color-picker v-model="editingColor" size="small" />
              <el-button type="primary" link size="small" @click="saveEdit">保存</el-button>
              <el-button link size="small" @click="cancelEdit">取消</el-button>
            </template>
            
            <template v-else>
              <span class="tag-name">{{ tag.name }}</span>
              <el-button type="primary" link size="small" @click="startEdit(tag)">编辑</el-button>
              <el-button type="danger" link size="small" @click="deleteTag(tag.id)">删除</el-button>
            </template>
          </div>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { useTagStore } from '@/stores/tag'
import { ElMessage, ElMessageBox } from 'element-plus'

defineProps({
  modelValue: Boolean
})

defineEmits(['update:modelValue'])

const tagStore = useTagStore()

const newTagName = ref('')
const newTagColor = ref('#409EFF')
const adding = ref(false)

const editingId = ref('')
const editingName = ref('')
const editingColor = ref('')

// 添加标签
const addTag = async () => {
  if (!newTagName.value.trim()) {
    ElMessage.warning('请输入标签名称')
    return
  }
  
  adding.value = true
  try {
    await tagStore.createTag({
      name: newTagName.value.trim(),
      color: newTagColor.value
    })
    newTagName.value = ''
    newTagColor.value = '#409EFF'
  } finally {
    adding.value = false
  }
}

// 开始编辑
const startEdit = (tag) => {
  editingId.value = tag.id
  editingName.value = tag.name
  editingColor.value = tag.color
}

// 保存编辑
const saveEdit = async () => {
  if (!editingName.value.trim()) {
    ElMessage.warning('标签名称不能为空')
    return
  }
  
  await tagStore.updateTag(editingId.value, {
    name: editingName.value.trim(),
    color: editingColor.value
  })
  cancelEdit()
}

// 取消编辑
const cancelEdit = () => {
  editingId.value = ''
  editingName.value = ''
  editingColor.value = ''
}

// 删除标签
const deleteTag = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个标签吗？', '确认删除', {
      type: 'warning'
    })
    await tagStore.deleteTag(id)
  } catch {
    // 取消删除
  }
}
</script>

<style lang="scss" scoped>
.tag-manager {
  .add-tag {
    margin-bottom: 16px;
  }
  
  .tag-list {
    max-height: 400px;
    overflow-y: auto;
    
    .empty-state {
      padding: 20px 0;
    }
    
    .tag-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px;
      border-radius: 8px;
      margin-bottom: 8px;
      background: #f5f7fa;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .tag-preview {
        width: 16px;
        height: 16px;
        border-radius: 4px;
      }
      
      .tag-name {
        flex: 1;
        color: #303133;
      }
    }
  }
}
</style>
