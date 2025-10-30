<template>
  <div class="user-navbar">
    <el-menu
      :default-active="activeIndex"
      class="navbar-menu"
      mode="horizontal"
      router
    >
      <img src="@/assets/icon.png" alt="Logo" class="logo" />
      <el-menu-item index="/Home">首页</el-menu-item>
      <el-menu-item index="/employment">就业数据</el-menu-item>
      <el-menu-item index="/job-data">岗位数据</el-menu-item>
      <el-menu-item index="/match">职业匹配</el-menu-item>
      <el-menu-item index="/resume">我的简历</el-menu-item>
      
      <!-- 管理员控制台菜单项 -->
      <el-menu-item v-if="isAdmin" index="/admin" class="admin-menu-item">
        <el-icon><Setting /></el-icon>
        管理员控制台
      </el-menu-item>
      
      <!-- 右侧用户菜单 -->
      <div class="user-menu">
        <el-dropdown @command="handleCommand">
          <span class="user-dropdown">
            <el-avatar :size="32" :src="userStore.userInfo.avatar || defaultAvatar" />
            <span class="username">{{ userStore.userInfo.accountName || userStore.userInfo.username || '用户' }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                个人信息
              </el-dropdown-item>
              <el-dropdown-item v-if="!isAdmin" command="resume">
                <el-icon><Document /></el-icon>
                我的简历
              </el-dropdown-item>
              <el-dropdown-item command="settings">
                <el-icon><Setting /></el-icon>
                设置
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-menu>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { ArrowDown, User, Setting, SwitchButton, Document } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user.js'
import router from '@/router/index.js'

const route = useRoute()
const userStore = useUserStore()

// 默认头像
import defaultAvatar from '@/assets/default_img.jpg'

// 当前激活的菜单项
const activeIndex = computed(() => {
  return route.path
})

// 判断是否为管理员
const isAdmin = computed(() => {
  return userStore.userInfo && userStore.userInfo.role === 'admin'
})

// 处理下拉菜单命令
const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      // 如果是管理员，跳转到管理员个人信息页面
      if (isAdmin.value) {
        router.push('/admin/profile')
      } else {
        router.push('/profile')
      }
      break
    case 'admin':
      router.push('/admin')
      break
    case 'resume':
      router.push('/resume')
      break
    case 'settings':
      // 可以跳转到设置页面
      ElMessage.info('设置功能开发中...')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await userStore.logout()
      } catch (error) {
        // 用户取消
      }
      break
  }
}

// 组件挂载时检查登录状态
onMounted(() => {
  userStore.checkLoginStatus()
})
</script>

<style scoped>
.user-navbar {
  background: rgba(255, 255, 255, 0.97);
  backdrop-filter: blur(24px);
  border-bottom: 1.5px solid rgba(220, 230, 255, 0.25);
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.07);
  position: sticky;
  top: 0;
  z-index: 1000;
  transition: all 0.3s cubic-bezier(.4,0,.2,1);
}

.navbar-menu {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 56px;
  height: 85px;
  font-size: 18px;
  background: transparent;
  border: none;
  gap: 16px;
}

.navbar-menu :deep(.el-menu-item) {
  height: 68px;
  line-height: 68px;
  font-weight: 700;
  color: #01050e;
  border-bottom: none;
  position: relative;
  transition: all 0.25s cubic-bezier(.4,0,.2,1);
  margin: 0 18px;
  border-radius: 18px;
  letter-spacing: 0.5px;
  padding: 0 32px;
  box-shadow: none;
  background: none;
  outline: none;
  font-family: inherit;
  font-size: 18px;
}

.navbar-menu :deep(.el-menu-item:hover) {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.10), rgba(50, 50, 149, 0.10));
  color: #667eea;
  transform: translateY(-3px) scale(1.04);
  box-shadow: 0 2px 12px rgba(102, 126, 234, 0.08);
}

.navbar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, #aac8eb, #708db974);
  color: white;
  box-shadow: 0 6px 24px rgba(102, 126, 234, 0.13);
  transform: scale(1.06);
  border-radius: 16px;
}

.navbar-menu :deep(.el-menu-item.is-active::before) {
  content: '';
  position: absolute;
  bottom: 8px;
  left: 50%;
  transform: translateX(-50%);
  width: 36px;
  height: 4px;
  background: white;
  border-radius: 2px;
  opacity: 0.85;
  box-shadow: 0 1px 6px rgba(102, 126, 234, 0.10);
}

.logo {
  height: 56px;
  width: auto;
  margin-right: 24px;
  filter: drop-shadow(0 2px 6px rgba(0, 0, 0, 0.08));
  transition: all 0.3s cubic-bezier(.4,0,.2,1);
}

.logo:hover {
  transform: scale(1.08) rotate(-2deg);
  filter: drop-shadow(0 6px 16px rgba(0, 0, 0, 0.13));
}

.user-menu {
  display: flex;
  align-items: center;
  margin-left: 18px;
}

.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 14px 26px;
  border-radius: 50px;
  transition: all 0.3s cubic-bezier(.4,0,.2,1);
  background: rgba(255, 255, 255, 0.85);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  font-size: 17px;
}

.user-dropdown:hover {
  background: rgba(255, 255, 255, 0.98);
  transform: translateY(-2px) scale(1.03);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.10);
}

.username {
  margin: 0 12px;
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  letter-spacing: 0.5px;
}

.admin-menu-item {
  color: #f59e0b !important;
  font-weight: 600;
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.1), rgba(217, 119, 6, 0.1)) !important;
}

.admin-menu-item:hover {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.2), rgba(217, 119, 6, 0.2)) !important;
  color: #d97706 !important;
}

.admin-menu-item.is-active {
  background: linear-gradient(135deg, #f59e0b, #d97706) !important;
  color: white !important;
}

:deep(.el-dropdown-menu) {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 16px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  padding: 8px;
  min-width: 160px;
}

:deep(.el-dropdown-item) {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  color: #374151;
}

:deep(.el-dropdown-item:hover) {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(50, 50, 149, 0.1));
  color: #667eea;
  transform: translateX(4px);
}

:deep(.el-dropdown-item.is-divided) {
  border-top: 1px solid rgba(0, 0, 0, 0.1);
  margin-top: 8px;
  padding-top: 16px;
}

/* 响应式设计 */
@media (max-width: 900px) {
  .navbar-menu {
    padding: 0 10px;
    height: 70px;
    font-size: 15px;
  }
  .logo {
    height: 36px;
    margin-right: 8px;
  }
  .user-dropdown {
    padding: 10px 12px;
    font-size: 15px;
  }
  .navbar-menu :deep(.el-menu-item) {
    height: 48px;
    line-height: 48px;
    font-size: 15px;
    padding: 0 14px;
    margin: 0 6px;
    border-radius: 12px;
  }
}

@media (max-width: 600px) {
  .navbar-menu {
    padding: 0 2px;
    font-size: 13px;
    height: 54px;
  }
  .logo {
    height: 22px;
  }
  .username {
    display: none;
  }
  .navbar-menu :deep(.el-menu-item) {
    height: 36px;
    line-height: 36px;
    font-size: 12px;
    padding: 0 6px;
    margin: 0 2px;
    border-radius: 8px;
  }
  .user-dropdown {
    padding: 6px 6px;
    font-size: 12px;
  }
}
</style> 