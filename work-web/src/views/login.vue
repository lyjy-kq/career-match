<script setup>
import { User, Lock, Setting, Message, Phone } from '@element-plus/icons-vue'
import { ref, reactive, onMounted } from 'vue'

import { ElMessage } from "element-plus";
import router from "@/router/index.js";
import { 
  userRegisterService, 
  userLoginService, 
  adminLoginService,
  resetPasswordService,
  checkUsernameService,
  checkEmailService
} from "@/api/login.js";
import { useTokenStore } from "@/stores/token.js";
import { useUserStore } from "@/stores/user.js";

const useToken = useTokenStore()
const userStore = useUserStore()

//控制注册与登录表单的显示， 默认显示注册
const isRegister = ref(false)
const showForm = ref(false)
const showForgotPassword = ref(false)
const isAdminLogin = ref(false) // 新增：控制是否为管理员登录

const loginData = ref({
  username: "",
  password: ""
})

const adminLoginData = ref({
  username: "",
  password: "",
  inviteCode: ""
})

const registerData = ref({
  username: "",
  password: "",
  email: "",
  phone: ""
})

const forgotPasswordData = ref({
  email: ""
})

const register = async () => {
  //注册逻辑
  console.log(registerData.value)
  let result = await userRegisterService(registerData.value);
  if (result.data.code === 200) {
    ElMessage({
      message: result.message ? result.message : "注册成功",
      type: "success",
      plain: true
    })
    
    // 注册成功后设置token和用户信息
    if (result.data.data && result.data.data.token) {
      useToken.setToken(result.data.data.token)
      if (result.data.data.user) {
        userStore.setUserInfo(result.data.data.user)
      }
      await router.push('/Home')
    } else {
      // 如果没有返回token，切换到登录页面
      isRegister.value = false
    }
  } else {
    ElMessage({
      message: result.message ? result.message : "注册失败",
      type: "error",
      plain: true
    })
  }
}

const login = async () => {
  //登录逻辑
  let result = await userLoginService(loginData.value);
  if (result.data.code === 200) {
    ElMessage({
      message: result.message ? result.message : "登录成功",
      type: "success",
      plain: true
    })
    
    // 设置token
    useToken.setToken(result.data.data.token)
    
    // 设置用户信息
    if (result.data.data.user) {
      userStore.setUserInfo(result.data.data.user)
    }
    
    await router.push('/Home')
  } else {
    ElMessage({
      message: result.message ? result.message : "用户名和密码不匹配",
      type: "error",
      plain: true
    })
  }
}

const adminLogin = async () => {
  // 管理员登录逻辑
  try {
    // 构造参数：如果填写了邀请码，则只传邀请码，否则传账号密码
    let params = {};
    if (adminLoginData.value.inviteCode) {
      params.inviteCode = adminLoginData.value.inviteCode;
    } else {
      params.username = adminLoginData.value.username;
      params.password = adminLoginData.value.password;
    }
    let result = await adminLoginService(params);
    if (result.data.code === 200) {
      ElMessage({
        message: "管理员登录成功",
        type: "success",
        plain: true
      })
      useToken.setToken(result.data.data.token)
      if (result.data.data.user) {
        userStore.setUserInfo(result.data.data.user)
      }
      await router.push('/admin')
    } else {
      ElMessage({
        message: result.data.message || "管理员账号或密码错误",
        type: "error",
        plain: true
      })
    }
  } catch (error) {
    ElMessage({
      message: "管理员登录失败",
      type: "error",
      plain: true
    })
  }
}

const handleForgotPassword = async () => {
  if (!forgotPasswordData.value.email) {
    ElMessage.warning('请输入邮箱地址')
    return
  }
  
  try {
    const result = await resetPasswordService(forgotPasswordData.value.email)
    if (result.data.code === 200) {
      ElMessage.success('密码重置成功，新密码已发送到您的邮箱')
      showForgotPassword.value = false
      forgotPasswordData.value.email = ''
    } else {
      ElMessage.error(result.data.message || '密码重置失败')
    }
  } catch (error) {
    ElMessage.error('密码重置失败')
  }
}

const handleImageClick = () => {
  // 先让图片移动到左侧
  if (!showForm.value) {
    const imageElement = document.querySelector('.bg');
    imageElement.style.transition = 'all 0.5s ease';
    imageElement.style.transform = 'translateX(0%)';

    // 在动画结束后显示表单
    imageElement.addEventListener('transitionend', () => {
      showForm.value = true;
      imageElement.classList.remove('hover');
    }, { once: true });
  } else {
    const imageElement = document.querySelector('.bg');
    imageElement.style.transition = 'all 0.5s ease';
    imageElement.style.transform = 'translateX(50%)';
    showForm.value = false;
  }
}

const switchToAdminLogin = () => {
  isAdminLogin.value = true;
  showForgotPassword.value = false;
}

const switchToUserLogin = () => {
  isAdminLogin.value = false;
  showForgotPassword.value = false;
}

const rules = {
  username: [
    { required: "true", message: "请输入用户名", trigger: 'blur' },
    { min: 5, max: 16, message: "用户名长度为5至16字符", trigger: 'blur' }
  ],
  password: [
    { required: "true", message: "请输入密码", trigger: 'blur' },
    { min: 5, max: 16, message: "密码长度为5至16字符", trigger: 'blur' }
  ],
  email: [
    { required: "true", message: "请输入邮箱", trigger: 'blur' },
    { type: "email", message: "请输入正确的邮箱格式", trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: "请输入正确的手机号", trigger: 'blur' }
  ]
}

const loginRules = {
  username: [
    { required: "true", message: "请输入用户名", trigger: 'blur' },
    { min: 5, max: 16, message: "用户名长度为5至16字符", trigger: 'blur' }
  ],
  password: [
    { required: "true", message: "请输入密码", trigger: 'blur' },
    { min: 5, max: 16, message: "密码长度为5至16字符", trigger: 'blur' }
  ]
}

const adminLoginRules = {
  username: [
    { required: "true", message: "请输入管理员账号", trigger: 'blur' },
    { min: 3, max: 20, message: "账号长度为3至20字符", trigger: 'blur' }
  ],
  password: [
    { required: "true", message: "请输入管理员密码", trigger: 'blur' },
    { min: 6, max: 20, message: "密码长度为6至20字符", trigger: 'blur' }
  ]
}

const forgotPasswordRules = {
  email: [
    { required: "true", message: "请输入邮箱", trigger: 'blur' },
    { type: "email", message: "请输入正确的邮箱格式", trigger: 'blur' }
  ]
}

onMounted(() => {
  // 页面加载时自动显示表单
  setTimeout(() => {
    showForm.value = true;
  }, 500);
})

// 控制是否显示完整登录内容
const showFullLogin = ref(false);
const logoState = ref('center'); // 'center' or 'side'

const handleLogoClick = () => {
  if (logoState.value === 'center') {
    logoState.value = 'side';
    showFullLogin.value = true;
  } else {
    logoState.value = 'center';
    showFullLogin.value = false;
  }
};

</script>

<template class="dark">
  <div class="login-container">
    <!-- 动画Logo -->
    <img
      src="@/assets/TrueLogo.png"
      :class="['animated-logo', logoState]"
      @click="handleLogoClick"
    />
    <!-- 内容淡入淡出 -->
    <transition name="fade">
      <div v-if="showFullLogin" class="login-content">
        <!-- 品牌区和表单区原有内容（去掉品牌区Logo） -->
        <div class="brand-section">
          <div class="brand-content">
            <h1 class="brand-title gradient-text">你职我知</h1>
            <p class="brand-subtitle">智能职业匹配平台</p>
            <div class="brand-features">
              <div class="feature-item">
                <div class="feature-icon">🎯</div>
                <span>精准匹配</span>
              </div>
              <div class="feature-item">
                <div class="feature-icon">🚀</div>
                <span>快速推荐</span>
              </div>
              <div class="feature-item">
                <div class="feature-icon">💡</div>
                <span>智能分析</span>
              </div>
            </div>
          </div>
        </div>
        <div class="form-section" v-show="showForm">
          <!-- 注册表单 -->
          <div class="form-card" v-if="isRegister && !showForgotPassword">
            <div class="form-header">
              <h2 class="form-title">创建账号</h2>
              <p class="form-subtitle">加入我们，开启职业新篇章</p>
            </div>
            <el-form ref="form" size="large" autocomplete="off" :model="registerData" :rules="rules" class="modern-form">
              <el-form-item prop="username">
                <el-input :prefix-icon="User" placeholder="请输入用户名" v-model="registerData.username" class="modern-input"></el-input>
              </el-form-item>
              <el-form-item prop="password">
                <el-input :prefix-icon="Lock" type="password" placeholder="请输入密码" v-model="registerData.password" class="modern-input"></el-input>
              </el-form-item>
              <el-form-item prop="email">
                <el-input :prefix-icon="Message" placeholder="请输入邮箱" v-model="registerData.email" class="modern-input"></el-input>
              </el-form-item>
              <el-form-item prop="phone">
                <el-input :prefix-icon="Phone" placeholder="请输入手机号（可选）" v-model="registerData.phone" class="modern-input"></el-input>
              </el-form-item>
              <el-form-item>
                <el-button class="submit-btn btn-primary" @click="register" :loading="false">立即注册</el-button>
              </el-form-item>
            </el-form>
            <div class="form-footer">
              <el-link type="primary" :underline="false" @click="isRegister = false" class="switch-link">← 返回登录</el-link>
            </div>
          </div>
          <!-- 普通用户登录表单 -->
          <div class="form-card" v-if="!isRegister && !showForgotPassword && !isAdminLogin">
            <div class="form-header">
              <h2 class="form-title">欢迎回来</h2>
              <p class="form-subtitle">登录您的"你职我知"账号</p>
            </div>
            <el-form ref="form" size="large" autocomplete="off" :model="loginData" :rules="loginRules" class="modern-form">
              <el-form-item prop="username">
                <el-input :prefix-icon="User" placeholder="请输入用户名" v-model="loginData.username" class="modern-input"></el-input>
              </el-form-item>
              <el-form-item prop="password">
                <el-input name="password" :prefix-icon="Lock" type="password" placeholder="请输入密码" v-model="loginData.password" class="modern-input"></el-input>
              </el-form-item>
              <el-form-item class="form-options">
                <div class="options-row">
                  <el-checkbox class="remember-checkbox">记住我</el-checkbox>
                  <el-link type="primary" :underline="false" @click="showForgotPassword = true" class="forgot-link">忘记密码？</el-link>
                </div>
              </el-form-item>
              <el-form-item>
                <el-button class="submit-btn btn-primary" @click="login" :loading="false">登录</el-button>
              </el-form-item>
            </el-form>
            <div class="form-footer">
              <div class="footer-links">
                <el-link type="primary" :underline="false" @click="isRegister = true" class="switch-link">前往注册 →</el-link>
                <el-link type="warning" :underline="false" @click="switchToAdminLogin" class="admin-link"><Setting style="width: 1em; height: 1em; margin-right: 4px;"></Setting>管理员登录</el-link>
              </div>
            </div>
          </div>
          <!-- 管理员登录表单 -->
          <div class="form-card" v-if="!isRegister && !showForgotPassword && isAdminLogin">
            <div class="form-header">
              <h2 class="form-title">管理员登录</h2>
              <p class="form-subtitle">请输入管理员账号和密码，或直接输入邀请码</p>
            </div>
            <el-form ref="form" size="large" autocomplete="off" :model="adminLoginData" :rules="adminLoginRules" class="modern-form">
              <el-form-item prop="username">
                <el-input :prefix-icon="Setting" placeholder="请输入管理员账号" v-model="adminLoginData.username" class="modern-input"></el-input>
              </el-form-item>
              <el-form-item prop="password">
                <el-input name="password" :prefix-icon="Lock" type="password" placeholder="请输入管理员密码" v-model="adminLoginData.password" class="modern-input"></el-input>
              </el-form-item>
              <el-form-item label="邀请码" prop="inviteCode">
                <el-input placeholder="可选，输入邀请码可直接登录" v-model="adminLoginData.inviteCode" class="modern-input"></el-input>
              </el-form-item>
              <el-form-item>
                <el-button class="submit-btn btn-warning" @click="adminLogin" :loading="false"><Setting style="width: 1em; height: 1em; margin-right: 4px;"></Setting>管理员登录</el-button>
              </el-form-item>
            </el-form>
            <div class="form-footer">
              <el-link type="primary" :underline="false" @click="switchToUserLogin" class="switch-link">← 返回用户登录</el-link>
            </div>
          </div>
          <!-- 忘记密码表单 -->
          <div class="form-card" v-if="showForgotPassword">
            <div class="form-header">
              <h2 class="form-title">重置密码</h2>
              <p class="form-subtitle">我们将向您的邮箱发送重置链接</p>
            </div>
            <el-form ref="form" size="large" autocomplete="off" :model="forgotPasswordData" :rules="forgotPasswordRules" class="modern-form">
              <el-form-item prop="email">
                <el-input :prefix-icon="Message" placeholder="请输入您的邮箱地址" v-model="forgotPasswordData.email" class="modern-input"></el-input>
              </el-form-item>
              <el-form-item>
                <el-button class="submit-btn btn-primary" @click="handleForgotPassword" :loading="false">发送重置邮件</el-button>
              </el-form-item>
            </el-form>
            <div class="form-footer">
              <el-link type="primary" :underline="false" @click="showForgotPassword = false" class="switch-link">← 返回登录</el-link>
            </div>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  /* 背景由App.vue全局云朵提供，这里不再设置背景色 */
}

.login-content {
  display: flex;
  width: 100%;
  max-width: 1200px;
  height: 600px;
  background: transparent;
  backdrop-filter: blur(10px);
  border-radius: 20px;
  overflow: hidden;
  position: relative;
  z-index: 1;
}

/* 品牌区域 */
.brand-section {
  flex: 1;
  background: transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  cursor: pointer;
  transition: all 0.3s ease;
}

.brand-section:hover {
  transform: scale(1.02);
}

.brand-content {
  text-align: center;
  color: #2c3e50;
}

.brand-logo {
  width: 120px;
  height: auto;
  margin-bottom: 20px;
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.2));
}

.brand-title {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 10px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.brand-subtitle {
  font-size: 1.1rem;
  opacity: 0.9;
  margin-bottom: 30px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 1rem;
  opacity: 0.9;
}

.feature-icon {
  font-size: 1.5rem;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
}

/* 表单区域 */
.form-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  animation: slideIn 0.5s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.form-container {
  width: 100%;
  max-width: 400px;
}

.form-card {
  background: white;
  border-radius: 16px;
  padding: 40px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
}

.form-header {
  text-align: center;
  margin-bottom: 30px;
}

.form-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #2c3e50;
  margin-bottom: 8px;
  text-shadow: 0 1px 2px rgba(255, 255, 255, 0.8);
}

.form-subtitle {
  color: #4a5568;
  font-size: 0.95rem;
  text-shadow: 0 1px 2px rgba(255, 255, 255, 0.8);
}

.modern-form {
  .el-form-item {
    margin-bottom: 20px;
  }
}

.modern-input {
  :deep(.el-input__wrapper) {
    background: #f8fafc;
    border: 2px solid transparent;
    border-radius: 12px;
    padding: 12px 16px;
    transition: all 0.3s ease;
    box-shadow: none;
    
    &:hover {
      background: #f1f5f9;
    }
    
    &.is-focus {
      background: white;
      border-color: #667eea;
      box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
    }
  }
  
  :deep(.el-input__inner) {
    font-size: 1rem;
    color: #374151;
    
    &::placeholder {
      color: #9ca3af;
    }
  }
  
  :deep(.el-input__prefix) {
    color: #667eea;
  }
}

.submit-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: -100%;
    width: 100%;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
    transition: left 0.5s ease;
  }
  
  &:hover::before {
    left: 100%;
  }
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  }
}

.btn-primary {
  background: linear-gradient(135deg, #667eea, #323295);
  color: white;
}

.btn-warning {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: white;
}

.form-options {
  margin-bottom: 20px;
}

.options-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.remember-checkbox {
  :deep(.el-checkbox__label) {
    color: #6b7280;
    font-size: 0.9rem;
  }
}

.forgot-link {
  font-size: 0.9rem;
  color: #667eea;
  text-decoration: none;
  
  &:hover {
    color: #5a6fd8;
  }
}

.form-footer {
  margin-top: 30px;
  text-align: center;
}

.footer-links {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
}

.switch-link {
  font-size: 0.95rem;
  color: #667eea;
  text-decoration: none;
  transition: color 0.3s ease;
  
  &:hover {
    color: #5a6fd8;
  }
}

.admin-link {
  font-size: 0.95rem;
  color: #f59e0b;
  text-decoration: none;
  transition: color 0.3s ease;
  
  &:hover {
    color: #d97706;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-content {
    flex-direction: column;
    height: auto;
    margin: 20px;
  }
  
  .brand-section {
    padding: 30px 20px;
  }
  
  .brand-logo {
    width: 80px;
  }
  
  .brand-title {
    font-size: 2rem;
  }
  
  .form-section {
    padding: 30px 20px;
  }
  
  .form-card {
    padding: 30px 20px;
  }
  
  .footer-links {
    flex-direction: column;
    gap: 15px;
  }
}

@media (max-width: 480px) {
  .login-content {
    margin: 10px;
    border-radius: 16px;
  }
  
  .brand-section {
    padding: 20px;
  }
  
  .form-section {
    padding: 20px;
  }
  
  .form-card {
    padding: 20px;
  }
}
.center-logo {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  background: transparent;
  z-index: 2;
}
.main-logo {
  width: 180px;
  height: auto;
  transition: transform 0.3s;
}
.main-logo:hover {
  transform: scale(1.08);
}
.animated-logo {
  position: absolute;
  left: 50%;
  top: 50%;
  z-index: 10;
  width: 260px;
  height: auto;
  transform: translate(-50%, -50%) scale(1);
  transition: transform 0.5s cubic-bezier(.4,2,.6,1), left 0.5s, top 0.5s;
  cursor: pointer;
}
.animated-logo.side {
  left: 35%;
  top: 32%;
  transform: translate(-50%, -50%) scale(0.7);
}
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.5s;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
</style>