<template>
  <div class="login-container">
    <!-- 动态背景 -->
    <div class="bg-gradient"></div>
    <div class="bg-pattern"></div>
    
    <!-- 动态光效 -->
    <div class="glow-orbs">
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
    </div>
    
    <div class="login-wrapper">
      <!-- 左侧品牌区域 -->
      <div class="brand-section">
        <div class="brand-content">
          <div class="brand-logo">
            <div class="logo-icon">
              <svg viewBox="0 0 24 24" fill="none">
                <path d="M9 12L11 14L15 10" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
                <rect x="3" y="3" width="18" height="18" rx="5" stroke="currentColor" stroke-width="2"/>
              </svg>
            </div>
          </div>
          
          <h1 class="brand-title">TODO</h1>
          <p class="brand-tagline">简约高效的任务管理</p>
          
          <div class="features">
            <div class="feature-item">
              <div class="feature-icon">
                <svg viewBox="0 0 24 24" fill="none">
                  <path d="M12 8v4l3 3" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  <circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="2"/>
                </svg>
              </div>
              <div class="feature-text">
                <span class="feature-title">智能提醒</span>
                <span class="feature-desc">永不错过重要事项</span>
              </div>
            </div>
            
            <div class="feature-item">
              <div class="feature-icon icon-pink">
                <svg viewBox="0 0 24 24" fill="none">
                  <path d="M3 6h18M3 12h18M3 18h12" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                </svg>
              </div>
              <div class="feature-text">
                <span class="feature-title">分类管理</span>
                <span class="feature-desc">高效组织任务</span>
              </div>
            </div>
            
            <div class="feature-item">
              <div class="feature-icon icon-cyan">
                <svg viewBox="0 0 24 24" fill="none">
                  <path d="M3 12h4l3-9 4 18 3-9h4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
              <div class="feature-text">
                <span class="feature-title">数据统计</span>
                <span class="feature-desc">可视化效率分析</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧登录区域 -->
      <div class="login-section">
        <div class="login-card">
          <div class="login-header">
            <h2>欢迎回来</h2>
            <p>登录您的账户继续使用</p>
          </div>
          
          <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleLogin" class="login-form">
            <div class="form-group">
              <label class="form-label">用户名</label>
              <el-input 
                v-model="form.username" 
                placeholder="请输入用户名"
                size="large"
                class="modern-input"
              >
                <template #prefix>
                  <svg class="input-icon" viewBox="0 0 24 24" fill="none">
                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                    <circle cx="12" cy="7" r="4" stroke="currentColor" stroke-width="2"/>
                  </svg>
                </template>
              </el-input>
            </div>
            
            <div class="form-group">
              <label class="form-label">密码</label>
              <el-input 
                v-model="form.password" 
                type="password" 
                placeholder="请输入密码"
                size="large"
                show-password
                class="modern-input"
              >
                <template #prefix>
                  <svg class="input-icon" viewBox="0 0 24 24" fill="none">
                    <rect x="3" y="11" width="18" height="11" rx="2" stroke="currentColor" stroke-width="2"/>
                    <path d="M7 11V7a5 5 0 0 1 10 0v4" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                </template>
              </el-input>
            </div>
            
            <div class="form-options">
              <el-checkbox v-model="form.rememberMe" class="remember-checkbox">
                <span class="checkbox-text">记住登录状态</span>
              </el-checkbox>
            </div>
            
            <button 
              type="button"
              class="login-btn"
              :class="{ loading: loading }"
              :disabled="loading"
              @click="handleLogin"
            >
              <span class="btn-content">
                <template v-if="!loading">登 录</template>
                <template v-else>
                  <span class="spinner"></span>
                  登录中...
                </template>
              </span>
            </button>
          </el-form>
        </div>
        
        <p class="copyright">© 2026 TODO · 让效率触手可及</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  rememberMe: false
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  
  loading.value = true
  
  try {
    const res = await login(form)
    // 先设置 token
    userStore.setToken(res.data.token, form.rememberMe)
    // 获取用户信息（失败不影响登录）
    try {
      await userStore.fetchCurrentUser()
    } catch (e) {
      console.warn('获取用户信息失败', e)
    }
    ElMessage.success('登录成功')
    router.push('/')
  } catch (e) {
    console.error('登录失败', e)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #0a0a1a;
  position: relative;
  overflow: hidden;
}

.bg-gradient {
  position: absolute;
  inset: 0;
  background: 
    radial-gradient(ellipse 80% 60% at 20% -10%, rgba(99, 102, 241, 0.2), transparent 50%),
    radial-gradient(ellipse 60% 50% at 90% 100%, rgba(139, 92, 246, 0.15), transparent 50%);
}

.bg-pattern {
  position: absolute;
  inset: 0;
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.015) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.015) 1px, transparent 1px);
  background-size: 50px 50px;
}

.glow-orbs {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
  
  .orb {
    position: absolute;
    border-radius: 50%;
    filter: blur(80px);
    animation: orbFloat 25s infinite ease-in-out;
  }
  
  .orb-1 {
    width: 400px;
    height: 400px;
    background: linear-gradient(135deg, rgba(99, 102, 241, 0.35), rgba(139, 92, 246, 0.2));
    top: -150px;
    left: -100px;
  }
  
  .orb-2 {
    width: 350px;
    height: 350px;
    background: linear-gradient(135deg, rgba(236, 72, 153, 0.25), rgba(139, 92, 246, 0.15));
    bottom: -120px;
    right: -80px;
    animation-delay: -12s;
  }
}

@keyframes orbFloat {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(30px, -20px) scale(1.05); }
}

.login-wrapper {
  display: flex;
  width: 100%;
  max-width: 900px;
  min-height: 520px;
  margin: 20px;
  background: rgba(18, 18, 40, 0.85);
  backdrop-filter: blur(30px);
  border-radius: 24px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  overflow: hidden;
  position: relative;
  z-index: 1;
  box-shadow: 0 40px 80px rgba(0, 0, 0, 0.4);
}

.brand-section {
  flex: 1.15;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 45px;
  position: relative;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.06), rgba(139, 92, 246, 0.04));
  
  &::after {
    content: '';
    position: absolute;
    right: 0;
    top: 15%;
    bottom: 15%;
    width: 1px;
    background: linear-gradient(to bottom, transparent, rgba(255, 255, 255, 0.08), transparent);
  }
}

.brand-content {
  text-align: center;
  color: white;
  width: 100%;
  max-width: 320px;
}

.brand-logo {
  margin-bottom: 20px;
  
  .logo-icon {
    width: 72px;
    height: 72px;
    margin: 0 auto;
    background: linear-gradient(135deg, #6366f1, #8b5cf6);
    border-radius: 18px;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 15px 35px rgba(99, 102, 241, 0.4);
    
    svg {
      width: 36px;
      height: 36px;
      color: white;
    }
  }
}

.brand-title {
  font-size: 40px;
  font-weight: 800;
  letter-spacing: 6px;
  margin-bottom: 8px;
  background: linear-gradient(135deg, #fff, rgba(255, 255, 255, 0.8));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.brand-tagline {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.45);
  margin-bottom: 36px;
  letter-spacing: 1px;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  .feature-item {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 14px 18px;
    background: rgba(255, 255, 255, 0.03);
    border-radius: 12px;
    border: 1px solid rgba(255, 255, 255, 0.05);
    transition: all 0.3s ease;
    
    &:hover {
      background: rgba(255, 255, 255, 0.06);
      transform: translateX(6px);
    }
    
    .feature-icon {
      width: 40px;
      height: 40px;
      min-width: 40px;
      background: linear-gradient(135deg, rgba(99, 102, 241, 0.2), rgba(139, 92, 246, 0.15));
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      
      svg {
        width: 20px;
        height: 20px;
        color: #a5b4fc;
      }
      
      &.icon-pink {
        background: linear-gradient(135deg, rgba(236, 72, 153, 0.2), rgba(244, 114, 182, 0.15));
        
        svg { color: #f9a8d4; }
      }
      
      &.icon-cyan {
        background: linear-gradient(135deg, rgba(34, 211, 238, 0.2), rgba(6, 182, 212, 0.15));
        
        svg { color: #67e8f9; }
      }
    }
    
    .feature-text {
      display: flex;
      flex-direction: column;
      gap: 2px;
      text-align: left;
      min-width: 0;
      
      .feature-title {
        font-size: 14px;
        font-weight: 600;
        color: rgba(255, 255, 255, 0.85);
        white-space: nowrap;
      }
      
      .feature-desc {
        font-size: 12px;
        color: rgba(255, 255, 255, 0.4);
        white-space: nowrap;
      }
    }
  }
}

.login-section {
  flex: 0.85;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 45px;
}

.login-card {
  width: 100%;
  max-width: 320px;
}

.login-header {
  text-align: center;
  margin-bottom: 28px;
  
  h2 {
    font-size: 26px;
    font-weight: 700;
    color: white;
    margin-bottom: 6px;
  }
  
  p {
    font-size: 13px;
    color: rgba(255, 255, 255, 0.4);
  }
}

.login-form {
  .form-group {
    margin-bottom: 20px;
  }
  
  .form-label {
    display: block;
    font-size: 13px;
    font-weight: 500;
    color: rgba(255, 255, 255, 0.65);
    margin-bottom: 8px;
  }
  
  .input-icon {
    width: 18px;
    height: 18px;
    color: rgba(255, 255, 255, 0.35);
  }
  
  :deep(.modern-input) {
    .el-input__wrapper {
      background: rgba(255, 255, 255, 0.04);
      border: 1px solid rgba(255, 255, 255, 0.08);
      border-radius: 10px;
      padding: 4px 14px;
      box-shadow: none;
      transition: all 0.25s ease;
      
      &:hover {
        border-color: rgba(99, 102, 241, 0.4);
        background: rgba(255, 255, 255, 0.06);
      }
      
      &.is-focus {
        border-color: #6366f1;
        background: rgba(99, 102, 241, 0.08);
        box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.12);
      }
    }
    
    .el-input__inner {
      height: 42px;
      color: white;
      font-size: 14px;
      
      &::placeholder {
        color: rgba(255, 255, 255, 0.25);
      }
    }
    
    .el-input__suffix {
      color: rgba(255, 255, 255, 0.35);
    }
  }
}

.form-options {
  margin-bottom: 24px;
  
  :deep(.remember-checkbox) {
    .el-checkbox__input {
      .el-checkbox__inner {
        width: 16px;
        height: 16px;
        background: rgba(255, 255, 255, 0.05);
        border: 1px solid rgba(255, 255, 255, 0.15);
        border-radius: 4px;
      }
      
      &.is-checked .el-checkbox__inner {
        background: linear-gradient(135deg, #6366f1, #8b5cf6);
        border-color: transparent;
      }
    }
  }
  
  .checkbox-text {
    font-size: 13px;
    color: rgba(255, 255, 255, 0.5);
  }
}

.login-btn {
  width: 100%;
  height: 46px;
  border: none;
  border-radius: 10px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: white;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover:not(:disabled) {
    transform: translateY(-2px);
    box-shadow: 0 15px 35px rgba(99, 102, 241, 0.4);
  }
  
  &:disabled {
    opacity: 0.7;
    cursor: not-allowed;
  }
  
  .btn-content {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
  }
  
  .spinner {
    width: 18px;
    height: 18px;
    border: 2px solid rgba(255, 255, 255, 0.3);
    border-top-color: white;
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.copyright {
  margin-top: 30px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.25);
}

@media (max-width: 768px) {
  .login-wrapper {
    flex-direction: column;
    max-width: 400px;
    min-height: auto;
  }
  
  .brand-section {
    padding: 35px 30px;
    
    &::after { display: none; }
    
    .brand-logo .logo-icon {
      width: 60px;
      height: 60px;
      border-radius: 14px;
      
      svg { width: 30px; height: 30px; }
    }
    
    .brand-title { font-size: 32px; }
    .brand-tagline { margin-bottom: 24px; }
    
    .features {
      flex-direction: row;
      flex-wrap: wrap;
      justify-content: center;
      gap: 10px;
      
      .feature-item {
        padding: 12px 14px;
        
        .feature-text { display: none; }
      }
    }
  }
  
  .login-section {
    padding: 30px;
  }
}
</style>
