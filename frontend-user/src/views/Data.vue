<template>
  <div class="data-page">
    <el-row :gutter="20">
      <!-- 数据导出 -->
      <el-col :xs="24" :lg="12">
        <div class="card export-card">
          <div class="card-header">
            <el-icon :size="24" color="#409eff"><Download /></el-icon>
            <h3>数据导出</h3>
          </div>
          
          <el-form :label-position="isMobile ? 'top' : 'right'" label-width="100px">
            <el-form-item label="日期范围">
              <el-date-picker
                v-model="exportDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
                :teleported="false"
              />
            </el-form-item>
            
            <el-form-item label="文件格式">
              <el-radio-group v-model="exportFormat">
                <el-radio value="excel">Excel (.xlsx)</el-radio>
                <el-radio value="csv">CSV</el-radio>
              </el-radio-group>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleExport" :loading="exporting">
                <el-icon><Download /></el-icon>
                导出数据
              </el-button>
            </el-form-item>
          </el-form>
          
          <el-alert type="info" :closable="false" show-icon>
            导出内容包含待办事项和每日小计数据
          </el-alert>
        </div>
      </el-col>
      
      <!-- 数据备份 -->
      <el-col :xs="24" :lg="12">
        <div class="card backup-card">
          <div class="card-header">
            <el-icon :size="24" color="#67c23a"><FolderAdd /></el-icon>
            <h3>数据备份与恢复</h3>
          </div>
          
          <div class="backup-section">
            <h4>创建备份</h4>
            <p class="desc">将所有待办、标签、每日小计数据导出为JSON文件</p>
            <el-button type="primary" :loading="backing" @click="createBackup">
              <el-icon><FolderAdd /></el-icon>
              创建备份
            </el-button>
          </div>
          
          <el-divider />
          
          <div class="restore-section">
            <h4>恢复数据</h4>
            <p class="desc">从备份文件恢复数据（将追加到现有数据）</p>
            <el-upload
              :show-file-list="false"
              :before-upload="handleRestore"
              accept=".json"
            >
              <el-button type="warning" :loading="restoring">
                <el-icon><Upload /></el-icon>
                选择备份文件
              </el-button>
            </el-upload>
            
            <el-collapse style="margin-top: 12px;">
              <el-collapse-item title="查看备份文件格式示例">
                <pre class="format-example">{
  "todos": [
    {
      "title": "待办标题",
      "description": "描述",
      "status": "NOT_STARTED",
      "priority": "MEDIUM",
      "dueDate": "2026-02-20"
    }
  ],
  "tags": [
    { "name": "工作", "color": "#409eff" }
  ],
  "summaries": [
    {
      "summaryDate": "2026-02-15",
      "summary": "今日小结内容"
    }
  ]
}</pre>
              </el-collapse-item>
            </el-collapse>
          </div>
          
          <el-alert type="warning" :closable="false" show-icon style="margin-top: 16px;">
            请使用本系统"创建备份"导出的文件进行恢复，不支持其他格式
          </el-alert>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { Download, FolderAdd, Upload } from '@element-plus/icons-vue'
import { exportData, backup, restore } from '@/api/data'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const windowWidth = ref(window.innerWidth)
const isMobile = computed(() => windowWidth.value < 768)

const exportDateRange = ref([
  dayjs().subtract(29, 'day').format('YYYY-MM-DD'),
  dayjs().format('YYYY-MM-DD')
])
const exportFormat = ref('excel')
const exporting = ref(false)
const backing = ref(false)
const restoring = ref(false)

const handleResize = () => { windowWidth.value = window.innerWidth }

const handleExport = async () => {
  if (!exportDateRange.value || exportDateRange.value.length !== 2) {
    ElMessage.warning('请选择日期范围')
    return
  }
  
  const [startDate, endDate] = exportDateRange.value
  exporting.value = true
  
  try {
    const res = await exportData(exportFormat.value, startDate, endDate)
    
    const blob = new Blob([res], { 
      type: exportFormat.value === 'excel' 
        ? 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
        : 'text/csv;charset=utf-8'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `todo_export_${dayjs().format('YYYYMMDD')}.${exportFormat.value === 'excel' ? 'xlsx' : 'csv'}`
    link.click()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败', error)
    ElMessage.error('导出失败: ' + (error.message || '未知错误'))
  } finally {
    exporting.value = false
  }
}

const createBackup = async () => {
  backing.value = true
  try {
    const res = await backup()
    
    const blob = new Blob([res], { type: 'application/json' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `todo_backup_${dayjs().format('YYYYMMDD')}.json`
    link.click()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('备份创建成功')
  } catch (error) {
    console.error('备份失败', error)
    ElMessage.error('备份失败: ' + (error.message || '未知错误'))
  } finally {
    backing.value = false
  }
}

const handleRestore = async (file) => {
  try {
    await ElMessageBox.confirm(
      '确定要从此备份文件恢复数据吗？备份中的数据将追加到当前账户。',
      '确认恢复',
      { type: 'warning' }
    )
    
    restoring.value = true
    await restore(file)
    ElMessage.success('数据恢复成功')
  } catch (e) {
    if (e !== 'cancel') {
      console.error('恢复失败', e)
    }
  } finally {
    restoring.value = false
  }
  return false
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.data-page {
  max-width: 1200px;
  margin: 0 auto;
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;
  
  .card-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 24px;
    
    h3 {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      margin: 0;
    }
  }
}

.backup-section, .restore-section {
  h4 {
    font-size: 15px;
    font-weight: 500;
    margin-bottom: 8px;
    color: #303133;
  }
  
  .desc {
    font-size: 13px;
    color: #909399;
    margin-bottom: 12px;
  }
}

.format-example {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 8px;
  font-size: 12px;
  line-height: 1.6;
  color: #606266;
  overflow-x: auto;
  margin: 0;
}

/* 平板适配 */
@media (max-width: 992px) {
  .el-col {
    margin-bottom: 0;
  }
}

/* 手机适配 */
@media (max-width: 768px) {
  .card {
    padding: 20px;
    
    .card-header {
      margin-bottom: 20px;
      
      h3 { font-size: 16px; }
    }
  }
}

@media (max-width: 480px) {
  .card { padding: 16px; }
}
</style>
