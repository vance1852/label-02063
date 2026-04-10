<template>
  <div class="settings-page">
    <!-- 账户设置 -->
    <div class="card">
      <h3>账户设置</h3>
      <div class="setting-item">
        <div class="setting-label">当前用户</div>
        <div class="setting-value">{{ userStore.user?.username }}</div>
      </div>

      <el-divider />

      <h4>修改密码</h4>
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" :label-position="isMobile ? 'top' : 'right'" label-width="100px" class="password-form">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleChangePassword" :loading="changingPassword">
            修改密码
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 番茄钟设置 -->
    <div class="card">
      <h3>番茄钟设置</h3>
      <el-form ref="pomodoroFormRef" :model="pomodoroSettings" :rules="pomodoroRules" :label-position="isMobile ? 'top' : 'right'" label-width="120px" class="pomodoro-form">
        <el-form-item label="工作时长" prop="pomodoroWorkDuration">
          <el-slider v-model="pomodoroSettings.pomodoroWorkDuration" :min="1" :max="60" show-stops :marks="{15: '15', 25: '25', 45: '45'}"></el-slider>
          <div class="duration-display">{{ pomodoroSettings.pomodoroWorkDuration }} 分钟</div>
        </el-form-item>
        <el-form-item label="休息时长" prop="pomodoroBreakDuration">
          <el-slider v-model="pomodoroSettings.pomodoroBreakDuration" :min="1" :max="30" show-stops :marks="{5: '5', 10: '10', 15: '15'}"></el-slider>
          <div class="duration-display">{{ pomodoroSettings.pomodoroBreakDuration }} 分钟</div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSavePomodoroSettings" :loading="savingPomodoroSettings">
            保存设置
          </el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 数据管理 -->
    <div class="card">
      <h3>数据管理</h3>
      
      <div class="data-section">
        <h4>导出数据</h4>
        <p class="section-desc">将待办和小计数据导出为Excel或CSV文件</p>
        <div class="export-form">
          <el-date-picker
            v-model="exportDateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            :teleported="false"
          />
          <el-select v-model="exportFormat">
            <el-option label="Excel" value="excel" />
            <el-option label="CSV" value="csv" />
          </el-select>
          <el-button type="primary" @click="handleExport" :loading="exporting">导出</el-button>
        </div>
      </div>
      
      <el-divider />
      
      <div class="data-section">
        <h4>备份数据</h4>
        <p class="section-desc">将所有数据备份为JSON文件，可用于数据恢复</p>
        <el-button type="primary" @click="handleBackup" :loading="backing">备份数据</el-button>
      </div>
      
      <el-divider />
      
      <div class="data-section">
        <h4>恢复数据</h4>
        <p class="section-desc">从备份文件恢复数据（注意：会新增数据，不会覆盖现有数据）</p>
        <el-upload
          ref="uploadRef"
          :auto-upload="false"
          :limit="1"
          accept=".json"
          :on-change="handleFileChange"
          class="restore-upload"
        >
          <template #trigger>
            <el-button>选择文件</el-button>
          </template>
        </el-upload>
        <el-button 
          type="warning" 
          @click="handleRestore" 
          :loading="restoring"
          :disabled="!restoreFile"
          style="margin-top: 12px;"
        >
          恢复数据
        </el-button>
      </div>
    </div>
    
    <!-- 快捷键说明 -->
    <div class="card">
      <h3>快捷键说明</h3>
      <div class="shortcut-list">
        <div class="shortcut-item">
          <div class="keys">
            <kbd>Enter</kbd>
          </div>
          <span>在待办列表页快速打开新增弹窗</span>
        </div>
        <div class="shortcut-item">
          <div class="keys">
            <kbd>Ctrl</kbd> + <kbd>S</kbd>
          </div>
          <span>保存当前编辑内容（待办/小结）</span>
        </div>
        <div class="shortcut-item">
          <div class="keys">
            <kbd>Ctrl</kbd> + <kbd>N</kbd>
          </div>
          <span>在待办列表页新增待办</span>
        </div>
        <div class="shortcut-item">
          <div class="keys">
            <kbd>Esc</kbd>
          </div>
          <span>关闭当前弹窗</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { useUserStore } from '@/stores/user'
import { changePassword } from '@/api/auth'
import * as dataApi from '@/api/data'
import { getUserSettings, updateUserSettings } from '@/api/settings'

const userStore = useUserStore()
const passwordFormRef = ref()
const uploadRef = ref()
const windowWidth = ref(window.innerWidth)

const isMobile = computed(() => windowWidth.value < 768)

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const changingPassword = ref(false)
const exporting = ref(false)
const backing = ref(false)
const restoring = ref(false)
const restoreFile = ref(null)
const savingPomodoroSettings = ref(false)

const exportDateRange = ref([
  dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
  dayjs().format('YYYY-MM-DD')
])
const exportFormat = ref('excel')

// 番茄钟设置
const pomodoroFormRef = ref()
const pomodoroSettings = reactive({
  pomodoroWorkDuration: 25,
  pomodoroBreakDuration: 5
})

const pomodoroRules = {
  pomodoroWorkDuration: [
    { required: true, message: '请输入工作时长', trigger: 'change' },
    { type: 'number', min: 1, max: 120, message: '工作时长范围为1-120分钟', trigger: 'change' }
  ],
  pomodoroBreakDuration: [
    { required: true, message: '请输入休息时长', trigger: 'change' },
    { type: 'number', min: 1, max: 60, message: '休息时长范围为1-60分钟', trigger: 'change' }
  ]
}

const handleResize = () => { windowWidth.value = window.innerWidth }

const handleChangePassword = async () => {
  await passwordFormRef.value.validate()
  changingPassword.value = true
  
  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordFormRef.value.resetFields()
  } finally {
    changingPassword.value = false
  }
}

const handleExport = async () => {
  if (!exportDateRange.value || exportDateRange.value.length !== 2) {
    ElMessage.warning('请选择日期范围')
    return
  }
  
  exporting.value = true
  try {
    const res = await dataApi.exportData(
      exportFormat.value,
      exportDateRange.value[0],
      exportDateRange.value[1]
    )
    
    const blob = new Blob([res], { 
      type: exportFormat.value === 'excel' 
        ? 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
        : 'text/csv'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `todo_export_${dayjs().format('YYYYMMDD')}.${exportFormat.value === 'excel' ? 'xlsx' : 'csv'}`
    link.click()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } finally {
    exporting.value = false
  }
}

const handleBackup = async () => {
  backing.value = true
  try {
    const res = await dataApi.backup()
    
    const blob = new Blob([res], { type: 'application/json' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `todo_backup_${dayjs().format('YYYYMMDD')}.json`
    link.click()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('备份成功')
  } finally {
    backing.value = false
  }
}

const handleFileChange = (file) => {
  restoreFile.value = file.raw
}

const handleRestore = async () => {
  if (!restoreFile.value) {
    ElMessage.warning('请选择备份文件')
    return
  }

  restoring.value = true
  try {
    await dataApi.restore(restoreFile.value)
    ElMessage.success('数据恢复成功')
    restoreFile.value = null
    uploadRef.value.clearFiles()
  } finally {
    restoring.value = false
  }
}

// 加载用户设置
const loadSettings = async () => {
  try {
    const res = await getUserSettings()
    pomodoroSettings.pomodoroWorkDuration = res.data.pomodoroWorkDuration || 25
    pomodoroSettings.pomodoroBreakDuration = res.data.pomodoroBreakDuration || 5
  } catch (e) {
    console.error('加载设置失败:', e)
  }
}

// 保存番茄钟设置
const handleSavePomodoroSettings = async () => {
  await pomodoroFormRef.value.validate()
  savingPomodoroSettings.value = true

  try {
    await updateUserSettings({
      pomodoroWorkDuration: pomodoroSettings.pomodoroWorkDuration,
      pomodoroBreakDuration: pomodoroSettings.pomodoroBreakDuration
    })
    ElMessage.success('设置保存成功')
  } finally {
    savingPomodoroSettings.value = false
  }
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
  loadSettings()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.settings-page {
  max-width: 800px;
  margin: 0 auto;
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;
  
  h3 {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 20px;
  }
  
  h4 {
    font-size: 15px;
    font-weight: 500;
    color: #303133;
    margin: 0 0 8px;
  }
}

.setting-item {
  display: flex;
  align-items: center;
  gap: 16px;
  
  .setting-label {
    color: #909399;
    min-width: 80px;
  }
  
  .setting-value {
    color: #303133;
    font-weight: 500;
  }
}

.password-form {
  max-width: 400px;
}

.pomodoro-form {
  max-width: 500px;

  .duration-display {
    text-align: center;
    color: #409eff;
    font-weight: 600;
    font-size: 16px;
    margin-top: 8px;
  }

  :deep(.el-slider__marks-text) {
    font-size: 12px;
    color: #909399;
  }
}

.data-section {
  .section-desc {
    font-size: 13px;
    color: #909399;
    margin-bottom: 12px;
  }
  
  .export-form {
    display: flex;
    gap: 12px;
    align-items: center;
    flex-wrap: wrap;
    
    .el-select { width: 100px; }
  }
}

.shortcut-list {
  .shortcut-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 14px 0;
    border-bottom: 1px solid #ebeef5;
    
    &:last-child { border-bottom: none; }
    
    .keys {
      display: flex;
      align-items: center;
      gap: 6px;
      flex-shrink: 0;
    }
    
    kbd {
      display: inline-block;
      padding: 4px 10px;
      font-size: 12px;
      font-family: monospace;
      background: linear-gradient(180deg, #f5f7fa, #e4e7ed);
      border: 1px solid #dcdfe6;
      border-radius: 6px;
      box-shadow: 0 2px 0 #c0c4cc;
    }
    
    span {
      color: #606266;
      font-size: 14px;
    }
  }
}

/* 平板适配 */
@media (max-width: 768px) {
  .card { padding: 20px; }
  
  .password-form { max-width: 100%; }
  
  .data-section .export-form {
    flex-direction: column;
    align-items: stretch;
    
    .el-date-editor { width: 100% !important; }
    .el-select { width: 100%; }
    .el-button { width: 100%; }
  }
  
  .shortcut-list .shortcut-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}

/* 手机适配 */
@media (max-width: 480px) {
  .card {
    padding: 16px;
    
    h3 { font-size: 16px; }
  }
  
  .setting-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
}
</style>
