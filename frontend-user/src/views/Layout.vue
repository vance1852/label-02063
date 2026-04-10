<template>
  <el-container class="layout-container">
    <!-- 侧边栏 - PC/平板端 -->
    <el-aside v-if="!isMobile" :width="actualSidebarWidth" class="aside">
      <div class="logo" @click="router.push('/')">
        <el-icon :size="28"><Check /></el-icon>
        <span v-show="!isCollapsed" class="logo-text">TODO</span>
      </div>
      
      <el-menu
        :default-active="route.path"
        :collapse="isCollapsed"
        router
        class="menu"
      >
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/todos">
          <el-icon><List /></el-icon>
          <span>待办事项</span>
        </el-menu-item>
        <el-menu-item index="/summary">
          <el-icon><DataAnalysis /></el-icon>
          <span>每日小计</span>
        </el-menu-item>
        <el-menu-item index="/trash">
          <el-icon><Delete /></el-icon>
          <span>回收站</span>
        </el-menu-item>
        <el-menu-item index="/data">
          <el-icon><FolderOpened /></el-icon>
          <span>数据管理</span>
        </el-menu-item>
        <el-menu-item index="/pomodoro">
          <el-icon><Timer /></el-icon>
          <span>番茄钟</span>
        </el-menu-item>
        <el-menu-item index="/settings">
          <el-icon><Setting /></el-icon>
          <span>设置</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <!-- 移动端侧边栏遮罩 -->
    <div v-if="isMobile" class="sidebar-overlay" :class="{ show: showMobileSidebar }" @click="showMobileSidebar = false"></div>
    
    <!-- 移动端侧边栏 -->
    <div v-if="isMobile" class="mobile-sidebar" :class="{ show: showMobileSidebar }">
      <div class="mobile-sidebar-header">
        <div class="logo">
          <el-icon :size="24"><Check /></el-icon>
          <span>TODO</span>
        </div>
        <el-icon class="close-btn" :size="20" @click="showMobileSidebar = false"><Close /></el-icon>
      </div>
      
      <el-menu :default-active="route.path" router class="mobile-menu" @select="showMobileSidebar = false">
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/todos">
          <el-icon><List /></el-icon>
          <span>待办事项</span>
        </el-menu-item>
        <el-menu-item index="/summary">
          <el-icon><DataAnalysis /></el-icon>
          <span>每日小计</span>
        </el-menu-item>
        <el-menu-item index="/trash">
          <el-icon><Delete /></el-icon>
          <span>回收站</span>
        </el-menu-item>
        <el-menu-item index="/data">
          <el-icon><FolderOpened /></el-icon>
          <span>数据管理</span>
        </el-menu-item>
        <el-menu-item index="/pomodoro">
          <el-icon><Timer /></el-icon>
          <span>番茄钟</span>
        </el-menu-item>
        <el-menu-item index="/settings">
          <el-icon><Setting /></el-icon>
          <span>设置</span>
        </el-menu-item>
      </el-menu>
    </div>
    
    <el-container class="main-container">
      <!-- 顶部栏 -->
      <el-header class="header">
        <div class="header-left">
          <!-- 移动端菜单按钮 -->
          <el-icon v-if="isMobile" class="menu-btn" :size="32" @click="showMobileSidebar = true">
            <Operation />
          </el-icon>
          <!-- PC端折叠按钮 -->
          <el-icon v-if="!isMobile && !isTablet" class="collapse-btn" :size="20" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <span class="page-title">{{ currentPageTitle }}</span>
        </div>
        
        <div class="header-right">
          <el-badge :value="dueSoonCount" :hidden="dueSoonCount === 0" class="reminder-badge">
            <el-button :icon="Bell" circle size="small" @click="showReminder = true" />
          </el-badge>
          
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :icon="UserFilled" />
              <span v-if="!isMobile" class="username">{{ userStore.user?.username }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
    
    <!-- 移动端底部导航 -->
    <nav v-if="isMobile" class="bottom-nav">
      <router-link to="/" class="nav-item" :class="{ active: route.path === '/' }">
        <el-icon :size="20"><HomeFilled /></el-icon>
        <span>首页</span>
      </router-link>
      <router-link to="/todos" class="nav-item" :class="{ active: route.path === '/todos' }">
        <el-icon :size="20"><List /></el-icon>
        <span>待办</span>
      </router-link>
      <router-link to="/pomodoro" class="nav-item" :class="{ active: route.path === '/pomodoro' }">
        <el-icon :size="20"><Timer /></el-icon>
        <span>番茄钟</span>
      </router-link>
      <router-link to="/summary" class="nav-item" :class="{ active: route.path === '/summary' }">
        <el-icon :size="20"><DataAnalysis /></el-icon>
        <span>小计</span>
      </router-link>
      <router-link to="/settings" class="nav-item" :class="{ active: route.path === '/settings' }">
        <el-icon :size="20"><Setting /></el-icon>
        <span>设置</span>
      </router-link>
    </nav>
    
    <el-drawer v-model="showReminder" title="待办提醒" :size="isMobile ? '80%' : '400px'" :direction="isMobile ? 'btt' : 'rtl'">
      <div v-if="dueSoonTodos.length === 0" class="empty-reminder">
        <el-empty description="暂无即将到期的待办" />
      </div>
      <div v-else class="reminder-list">
        <div v-for="todo in dueSoonTodos" :key="todo.id" class="reminder-item" :class="{ overdue: todo.overdue }" @click="goToTodo()">
          <div class="reminder-title">{{ todo.title }}</div>
          <div class="reminder-date">
            <el-icon><Clock /></el-icon>
            {{ formatDate(todo.dueDate) }}
            <el-tag v-if="todo.overdue" type="danger" size="small">已过期</el-tag>
            <el-tag v-else type="warning" size="small">即将到期</el-tag>
          </div>
        </div>
      </div>
    </el-drawer>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Bell, UserFilled, Close, Operation, Check, HomeFilled, List, 
  DataAnalysis, Delete, FolderOpened, Setting, Fold, Expand, Clock, SwitchButton,
  Timer
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useTodoStore } from '@/stores/todo'
import { logout } from '@/api/auth'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const todoStore = useTodoStore()

const isCollapse = ref(false)
const showReminder = ref(false)
const showMobileSidebar = ref(false)
const windowWidth = ref(window.innerWidth)

// 响应式断点
const isMobile = computed(() => windowWidth.value < 768)
const isTablet = computed(() => windowWidth.value >= 768 && windowWidth.value < 992)

// 侧边栏是否折叠（平板自动折叠，PC端手动控制）
const isCollapsed = computed(() => isTablet.value || isCollapse.value)

// 实际侧边栏宽度
const actualSidebarWidth = computed(() => isCollapsed.value ? '64px' : '220px')

const currentPageTitle = computed(() => {
  const titles = { '/': '首页', '/todos': '待办事项', '/pomodoro': '番茄钟', '/summary': '每日小计', '/trash': '回收站', '/data': '数据管理', '/settings': '设置' }
  return titles[route.path] || ''
})

const dueSoonTodos = computed(() => todoStore.dueSoonTodos || [])
const dueSoonCount = computed(() => dueSoonTodos.value.length)

let reminderTimer = null

const handleResize = () => {
  windowWidth.value = window.innerWidth
  if (windowWidth.value >= 768) showMobileSidebar.value = false
}

const formatDate = (date) => dayjs(date).format('YYYY-MM-DD')
const goToTodo = () => { showReminder.value = false; router.push('/todos') }

const handleCommand = async (command) => {
  if (command === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    await logout()
    userStore.clearToken()
    router.push('/login')
    ElMessage.success('已退出登录')
  }
}

const checkReminder = async () => {
  try {
    await todoStore.fetchDueSoonTodos()
    // 自动弹出提醒（如果有即将到期的待办且用户未手动关闭）
    if (dueSoonTodos.value.length > 0 && !showReminder.value) {
      showReminder.value = true
    }
  } catch (e) {
    // ignore
  }
}

onMounted(() => {
  checkReminder()
  reminderTimer = setInterval(checkReminder, 5 * 60 * 1000)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (reminderTimer) clearInterval(reminderTimer)
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.layout-container { height: 100vh; overflow: hidden; }

.aside {
  background: linear-gradient(180deg, #1a1f36 0%, #2d3561 100%);
  transition: width 0.3s ease;
  overflow: hidden;
  flex-shrink: 0;
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    color: #fff;
    font-size: 22px;
    font-weight: bold;
    cursor: pointer;
    background: rgba(255, 255, 255, 0.05);
    
    .logo-text {
      background: linear-gradient(135deg, #409eff, #66b1ff);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }
  
  .menu {
    border-right: none;
    background: transparent;
    
    :deep(.el-menu-item) {
      color: rgba(255, 255, 255, 0.7);
      margin: 4px 8px;
      border-radius: 8px;
      
      &:hover { background: rgba(255, 255, 255, 0.1); color: #fff; }
      &.is-active {
        color: #fff;
        background: linear-gradient(135deg, rgba(64, 158, 255, 0.3), rgba(102, 177, 255, 0.2));
        .el-icon { color: #409eff; }
      }
    }
    
    // 折叠时图标居中
    &.el-menu--collapse {
      :deep(.el-menu-item) {
        padding: 0 !important;
        justify-content: center;
        text-align: center;
        
        .el-icon {
          margin: 0 !important;
        }
        
        span {
          display: none;
        }
      }
    }
  }
}

.main-container { flex: 1; overflow: hidden; display: flex; flex-direction: column; }

.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
  flex-shrink: 0;
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .collapse-btn, .menu-btn {
      cursor: pointer;
      color: #606266;
      padding: 10px;
      border-radius: 8px;
      transition: all 0.2s;
      &:hover { color: #409EFF; background: #ecf5ff; }
    }
    
    .menu-btn {
      padding: 14px;
      background: #f5f7fa;
      border-radius: 12px;
      min-width: 48px;
      min-height: 48px;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    
    .page-title { font-size: 16px; font-weight: 600; color: #303133; }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .reminder-badge :deep(.el-badge__content) { top: 6px; right: 6px; }
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      padding: 6px 12px;
      border-radius: 20px;
      transition: background 0.2s;
      &:hover { background: #f5f7fa; }
      .username { color: #606266; font-size: 14px; }
    }
  }
}

.main { background: #f5f7fa; padding: 20px; overflow-y: auto; flex: 1; }

.sidebar-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 999;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.3s;
  &.show { opacity: 1; pointer-events: auto; }
}

.mobile-sidebar {
  position: fixed;
  top: 0; left: 0; bottom: 0;
  width: 280px;
  background: linear-gradient(180deg, #1a1f36 0%, #2d3561 100%);
  z-index: 1000;
  transform: translateX(-100%);
  transition: transform 0.3s ease;
  &.show { transform: translateX(0); }
  
  .mobile-sidebar-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16px 20px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    
    .logo { display: flex; align-items: center; gap: 10px; color: #fff; font-size: 20px; font-weight: bold; }
    .close-btn { color: rgba(255, 255, 255, 0.7); cursor: pointer; padding: 8px; &:hover { color: #fff; } }
  }
  
  .mobile-menu {
    border-right: none;
    background: transparent;
    :deep(.el-menu-item) {
      color: rgba(255, 255, 255, 0.7);
      height: 50px;
      line-height: 50px;
      &:hover { background: rgba(255, 255, 255, 0.1); color: #fff; }
      &.is-active { color: #fff; background: linear-gradient(90deg, rgba(64, 158, 255, 0.3), transparent); border-left: 3px solid #409eff; }
    }
  }
}

.bottom-nav {
  position: fixed;
  bottom: 0; left: 0; right: 0;
  height: 60px;
  background: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.08);
  z-index: 100;
  display: flex;
  
  .nav-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 4px;
    color: #909399;
    text-decoration: none;
    font-size: 11px;
    transition: color 0.2s;
    &.active { color: #409eff; }
    &:active { background: #f5f7fa; }
  }
}

.reminder-list {
  .reminder-item {
    padding: 16px;
    border-radius: 12px;
    background: #f5f7fa;
    margin-bottom: 12px;
    cursor: pointer;
    transition: all 0.2s;
    &:hover { background: #ebeef5; }
    &.overdue { background: #fef0f0; border-left: 3px solid #f56c6c; }
    .reminder-title { font-size: 15px; font-weight: 500; margin-bottom: 8px; color: #303133; }
    .reminder-date { display: flex; align-items: center; gap: 6px; color: #909399; font-size: 13px; }
  }
}

.empty-reminder { padding: 40px 0; }

/* 手机端 */
@media (max-width: 768px) {
  .header { padding: 0 16px; }
  .main { padding: 16px; padding-bottom: 76px; }
}

@media (max-width: 480px) {
  .header { padding: 0 12px; .header-left .page-title { font-size: 15px; } }
  .main { padding: 12px; padding-bottom: 72px; }
}
</style>
