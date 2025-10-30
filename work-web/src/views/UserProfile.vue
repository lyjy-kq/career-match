<template>
  <div class="user-profile">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span class="title">个人信息管理</span>
        </div>
      </template>
      
      <el-row :gutter="30">
        <!-- 左侧：头像和基本信息 -->
        <el-col :span="8">
          <div class="avatar-section">
            <el-avatar :size="150" :src="userInfo.avatar || defaultAvatar" @click="showViewAvatarDialog = true" class="clickable-avatar" />
            <div class="avatar-actions">
              <el-button type="primary" size="small" @click="showAvatarDialog = true" style="margin-top: 15px;">
                更换头像
              </el-button>
              <el-button type="info" size="small" @click="showViewAvatarDialog = true" style="margin-top: 15px;" v-if="userInfo.avatar">
                查看头像
              </el-button>
            </div>
          </div>
          
          <div class="user-stats">
            <h2>账户信息</h2>
            <el-descriptions direction="vertical" :column="1" border>
              <el-descriptions-item label="用户名">{{ userInfo.username || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="账户名称">{{ userInfo.accountName || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="邮箱">{{ userInfo.email || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="手机号">{{ userInfo.phone || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="注册时间">{{ formatDate(userInfo.createTime) }}</el-descriptions-item>
              <el-descriptions-item label="最后更新">{{ formatDate(userInfo.updateTime) }}</el-descriptions-item>
            </el-descriptions>
          </div>
          
          <!-- 简历管理入口 -->
          <div class="resume-section">
            <h2>简历管理</h2>
            <div class="resume-actions">
              <el-button type="primary" @click="goToResume">查看简历</el-button>
              <el-button type="success" @click="goToEditResume">编辑简历</el-button>
            </div>
          </div>
        </el-col>
        
        <!-- 右侧：详细信息 -->
        <el-col :span="16">
          <div class="info-section">
            <div class="section-header">
              <h2>个人资料</h2>
              <el-button 
                :type="isEditing ? 'danger' : 'primary'" 
                size="small" 
                @click="toggleEditMode"
                :icon="isEditing ? Close : Edit"
              >
                {{ isEditing ? '取消编辑' : '编辑资料' }}
              </el-button>
            </div>
            
            <!-- 只读模式 -->
            <div v-if="!isEditing" class="info-display">
              <el-descriptions direction="vertical" :column="1" border>
                <el-descriptions-item label="用户名">{{ userInfo.username || '未设置' }}</el-descriptions-item>
                <el-descriptions-item label="账户名称">
                  <span v-if="userInfo.accountName">{{ userInfo.accountName }}</span>
                  <el-tag v-else type="info" size="small">未设置</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="邮箱">
                  <span v-if="userInfo.email">{{ userInfo.email }}</span>
                  <el-tag v-else type="info" size="small">未设置</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="手机号">
                  <span v-if="userInfo.phone">{{ userInfo.phone }}</span>
                  <el-tag v-else type="info" size="small">未设置</el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </div>
            
            <!-- 编辑模式 -->
            <div v-else class="info-edit">
              <el-form ref="userFormRef" :model="userForm" :rules="userRules" label-width="100px" status-icon>
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="userForm.username" placeholder="请输入用户名" clearable />
                </el-form-item>
                
                <el-form-item label="账户名称" prop="accountName">
                  <el-input v-model="userForm.accountName" placeholder="请输入账户名称" clearable />
                </el-form-item>
                
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="userForm.email" placeholder="请输入邮箱" clearable>
                    <template #prefix>
                      <el-icon><Message /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="userForm.phone" placeholder="请输入手机号" clearable>
                    <template #prefix>
                      <el-icon><Phone /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                
                <el-form-item>
                  <el-button type="primary" @click="updateUserInfo" :loading="submitLoading">保存修改</el-button>
                  <el-button @click="resetForm">重置</el-button>
                </el-form-item>
              </el-form>
            </div>
          </div>
          
          <el-divider content-position="center">安全设置</el-divider>
          
          <div class="security-section">
            <div class="section-header">
              <h2>账户安全</h2>
              <div class="security-buttons">
                <el-button 
                  type="warning" 
                  size="large" 
                  @click="showPasswordDialog = true"
                >
                  修改密码
                </el-button>
                <el-button 
                  type="danger" 
                  size="large" 
                  @click="showDeleteDialog = true"
                >
                  删除账户
                </el-button>
              </div>
            </div>
            
            <el-descriptions direction="vertical" :column="1" border>
              <el-descriptions-item label="密码状态">
                <el-tag type="success">已设置</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="账户状态">
                <el-tag type="success">正常</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="安全提示">
                <div class="security-tips">
                  <el-alert
                    title="定期更换密码可以提高账户安全性"
                    type="info"
                    :closable="false"
                    show-icon
                  ></el-alert>
                </div>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-col>
      </el-row>
    </el-card>
    
    <!-- 头像上传对话框 -->
    <el-dialog v-model="showAvatarDialog" title="更换头像" width="400px">
      <el-upload
        class="avatar-uploader"
        action="#"
        :show-file-list="false"
        :before-upload="beforeAvatarUpload"
        :http-request="uploadAvatar"
      >
        <img v-if="avatarUrl" :src="avatarUrl" class="avatar" />
        <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
      </el-upload>
      <div class="upload-hint">点击上传，或拖拽图片到此处</div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAvatarDialog = false">取消</el-button>
          <el-button type="primary" @click="confirmAvatarUpload" :loading="uploadLoading">确认</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 修改密码对话框 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="400px">
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px" status-icon>
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showPasswordDialog = false">取消</el-button>
          <el-button type="primary" @click="changePassword" :loading="passwordLoading">确认修改</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 删除账户确认对话框 -->
    <el-dialog v-model="showDeleteDialog" title="删除账户" width="400px">
      <el-alert type="warning" :closable="false" show-icon>
        <b>警告：此操作将永久删除您的账户，所有数据将无法恢复！</b>
      </el-alert>
      <div style="margin: 20px 0;">
        <p>请输入"DELETE"确认删除：</p>
        <el-input v-model="deleteConfirm" placeholder="DELETE" />
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showDeleteDialog = false">取消</el-button>
          <el-button type="danger" @click="deleteAccount" :disabled="deleteConfirm !== 'DELETE'" :loading="deleteLoading">
            确认删除
          </el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 查看头像对话框 -->
    <el-dialog v-model="showViewAvatarDialog" title="查看头像" width="auto" :append-to-body="true">
      <div class="view-avatar-container">
        <div class="view-avatar-controls">
          <el-button-group>
            <el-button :icon="ZoomIn" @click="zoomAvatar(0.1)" title="放大"></el-button>
            <el-button :icon="ZoomOut" @click="zoomAvatar(-0.1)" title="缩小"></el-button>
            <el-button :icon="RefreshRight" @click="resetZoom" title="重置"></el-button>
            <el-button :icon="Download" @click="downloadAvatar" title="下载"></el-button>
          </el-button-group>
        </div>
        <div class="view-avatar-wrapper" ref="avatarWrapper">
          <img 
            :src="userInfo.avatar || defaultAvatar" 
            class="view-avatar-image" 
            :style="{ transform: `scale(${avatarZoom})` }"
            ref="viewAvatarImage"
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, 
  Message, 
  Phone, 
  Edit, 
  Delete, 
  ZoomIn, 
  ZoomOut, 
  RefreshRight, 
  Download,
  Close,
  Key
} from '@element-plus/icons-vue'
import { 
  getUserInfoService, 
  updateUserInfoService, 
  changePasswordService, 
  updateAvatarService, 
  deleteAccountService 
} from '@/api/login.js'
import { useUserStore } from '@/stores/user.js'
import router from '@/router/index.js'

const userStore = useUserStore()

// 响应式数据
const userInfo = ref({})
const userForm = reactive({
  username: '',
  accountName: '',
  email: '',
  phone: ''
})
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 对话框控制
const showAvatarDialog = ref(false)
const showPasswordDialog = ref(false)
const showDeleteDialog = ref(false)
const showViewAvatarDialog = ref(false)
const avatarUrl = ref('')
const deleteConfirm = ref('')

// 加载状态
const submitLoading = ref(false)
const uploadLoading = ref(false)
const passwordLoading = ref(false)
const deleteLoading = ref(false)

// 表单引用
const userFormRef = ref(null)
const passwordFormRef = ref(null)

// 默认头像
import defaultAvatar from '@/assets/default_img.jpg'

// 表单验证规则
const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  accountName: [
    { required: true, message: '请输入账户名称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 头像查看相关
const avatarZoom = ref(1);
const viewAvatarImage = ref(null);
const avatarWrapper = ref(null);

// 放大缩小头像
const zoomAvatar = (delta) => {
  const newZoom = avatarZoom.value + delta;
  if (newZoom >= 0.5 && newZoom <= 3) {
    avatarZoom.value = newZoom;
  }
};

// 重置缩放
const resetZoom = () => {
  avatarZoom.value = 1;
};

// 下载头像
const downloadAvatar = () => {
  if (!userInfo.value.avatar) {
    ElMessage.warning('没有可下载的头像');
    return;
  }
  
  try {
    // 创建一个临时链接
    const link = document.createElement('a');
    link.href = userInfo.value.avatar;
    link.download = `avatar-${userInfo.value.username || 'user'}.jpg`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    ElMessage.success('头像下载成功');
  } catch (error) {
    console.error('下载头像失败:', error);
    ElMessage.error('下载头像失败');
  }
};

// 监听对话框打开，重置缩放
watch(showViewAvatarDialog, (newVal) => {
  if (newVal) {
    resetZoom();
  }
});

// 获取用户信息
const loadUserInfo = async () => {
  try {
    console.log('开始获取用户信息，Token:', userStore.token);
    const response = await getUserInfoService();
    console.log('用户信息接口返回:', response);
    
    if (response.data.code === 200) {
      // 打印原始响应数据，检查字段名称和值
      console.log('原始用户数据:', JSON.stringify(response.data.data));
      
      // 确保数据中的accountName字段正确处理
      const userData = response.data.data;
      if (userData.account_name && !userData.accountName) {
        userData.accountName = userData.account_name;
      }
      
      userInfo.value = userData;
      console.log('获取到用户信息:', userInfo.value);
      console.log('账户名称字段值:', userInfo.value.accountName);
      console.log('账户名称是否为空:', !userInfo.value.accountName);
      
      // 填充表单
      userForm.username = userInfo.value.username || '';
      userForm.accountName = userInfo.value.accountName || '';
      userForm.email = userInfo.value.email || '';
      userForm.phone = userInfo.value.phone || '';
    } else {
      ElMessage.warning('获取用户信息失败: ' + (response.data.message || '未知错误'));
      console.error('接口返回错误:', response.data);
      
      // 如果接口返回失败，尝试使用store中的用户信息
      if (userStore.userInfo && Object.keys(userStore.userInfo).length > 0) {
        console.log('使用store中的用户信息作为备选:', userStore.userInfo);
        userInfo.value = userStore.userInfo;
        userForm.username = userInfo.value.username || '';
        userForm.accountName = userInfo.value.accountName || '';
        userForm.email = userInfo.value.email || '';
        userForm.phone = userInfo.value.phone || '';
      } else {
        console.warn('store中也没有用户信息');
      }
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败，请检查网络连接');
    console.error('获取用户信息错误:', error);
    
    // 在捕获到异常的情况下，检查是否登录，如果未登录则跳转到登录页
    if (!userStore.token) {
      console.warn('未检测到登录token，跳转到登录页');
      ElMessage.warning('请先登录');
      setTimeout(() => {
        router.push('/');
      }, 1500);
    }
  }
}

// 编辑模式控制
const isEditing = ref(false);

// 切换编辑模式
const toggleEditMode = () => {
  if (isEditing.value) {
    // 如果当前是编辑模式，切换到只读模式
    isEditing.value = false;
    // 重置表单，防止未保存的更改
    resetForm();
  } else {
    // 如果当前是只读模式，切换到编辑模式
    isEditing.value = true;
  }
};

// 更新用户信息后切换回只读模式
const updateUserInfo = async () => {
  try {
    await userFormRef.value.validate()
    submitLoading.value = true
    
    // 打印更新前的表单数据
    console.log('准备更新用户信息:', userForm);
    
    const response = await updateUserInfoService(userForm)
    console.log('更新用户信息响应:', response);
    
    if (response.data.code === 200) {
      ElMessage.success('更新成功')
      
      // 立即获取最新的用户信息
      const userResponse = await getUserInfoService();
      if (userResponse.data.code === 200) {
        // 确保数据中的accountName字段正确处理
        const userData = userResponse.data.data;
        if (userData.account_name && !userData.accountName) {
          userData.accountName = userData.account_name;
        }
        
        userInfo.value = userData;
        console.log('更新后获取的用户信息:', userInfo.value);
        console.log('账户名称字段值:', userInfo.value.accountName);
        
        // 确保表单数据与最新的用户信息同步
        userForm.username = userInfo.value.username || '';
        userForm.accountName = userInfo.value.accountName || '';
        userForm.email = userInfo.value.email || '';
        userForm.phone = userInfo.value.phone || '';
        
        // 更新用户store中的信息
        if (userStore.userInfo) {
          userStore.setUserInfo(userInfo.value);
        }
      }
      
      // 更新成功后切换回只读模式
      isEditing.value = false;
    } else {
      ElMessage.error(response.data.message || '更新失败')
      console.error('更新用户信息失败:', response.data);
    }
  } catch (error) {
    if (error) { // 非表单验证错误
      ElMessage.error('更新失败，请稍后重试')
      console.error('更新用户信息错误:', error)
    }
  } finally {
    submitLoading.value = false
  }
}

// 重置表单
const resetForm = () => {
  userFormRef.value.resetFields()
  userForm.username = userInfo.value.username || ''
  userForm.accountName = userInfo.value.accountName || ''
  userForm.email = userInfo.value.email || ''
  userForm.phone = userInfo.value.phone || ''
}

// 头像上传前验证
const beforeAvatarUpload = (file) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('上传头像图片只能是 JPG/PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('上传头像图片大小不能超过 2MB!')
  }
  return isJPG && isLt2M
}

// 上传头像
const uploadAvatar = (options) => {
  const reader = new FileReader()
  reader.readAsDataURL(options.file)
  reader.onload = () => {
    avatarUrl.value = reader.result;
  }
}

// 确认头像上传
const confirmAvatarUpload = async () => {
  if (!avatarUrl.value) {
    ElMessage.warning('请先选择头像')
    return
  }
  
  try {
    uploadLoading.value = true
    console.log('准备上传头像');
    
    const response = await updateAvatarService(avatarUrl.value)
    console.log('头像上传响应:', response);
    
    if (response.data.code === 200) {
      ElMessage.success('头像更新成功')
      userInfo.value.avatar = avatarUrl.value
      // 更新用户store中的头像
      if (userStore.userInfo) {
        userStore.userInfo.avatar = avatarUrl.value
      }
      showAvatarDialog.value = false
      avatarUrl.value = ''
    } else {
      ElMessage.error(response.data.message || '头像更新失败')
      console.error('头像更新失败，响应数据:', response.data);
    }
  } catch (error) {
    ElMessage.error('头像更新失败，请稍后重试')
    console.error('头像上传错误:', error);
    if (error.response) {
      console.error('错误状态:', error.response.status);
      console.error('错误数据:', error.response.data);
    }
  } finally {
    uploadLoading.value = false
  }
}

// 修改密码
const changePassword = async () => {
  try {
    await passwordFormRef.value.validate()
    passwordLoading.value = true
    const response = await changePasswordService({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    if (response.data.code === 200) {
      ElMessage.success('密码修改成功')
      showPasswordDialog.value = false
      // 清空表单
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      // 可选：引导用户重新登录
      ElMessageBox.confirm('密码已修改成功，是否立即重新登录？', '提示', {
        confirmButtonText: '重新登录',
        cancelButtonText: '稍后登录',
        type: 'info'
      }).then(() => {
        userStore.logout()
      }).catch(() => {})
    } else {
      ElMessage.error(response.data.message || '密码修改失败，请确认原密码是否正确')
    }
  } catch (error) {
    if (error) { // 非表单验证错误
      ElMessage.error('密码修改失败，请稍后重试')
      console.error('修改密码错误:', error)
    }
  } finally {
    passwordLoading.value = false
  }
}

// 删除账户
const deleteAccount = async () => {
  try {
    deleteLoading.value = true
    
    const response = await deleteAccountService()
    if (response.data.code === 200) {
      ElMessage.success('账户删除成功')
      ElMessageBox.alert('您的账户已成功删除，感谢您使用我们的服务', '操作成功', {
        confirmButtonText: '确定',
        callback: () => {
          userStore.logout()
        }
      })
    } else {
      ElMessage.error(response.data.message || '账户删除失败')
    }
  } catch (error) {
    ElMessage.error('账户删除失败，请稍后重试')
    console.error('删除账户错误:', error)
  } finally {
    deleteLoading.value = false
    showDeleteDialog.value = false
    deleteConfirm.value = ''
  }
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '未知'
  try {
    const date = new Date(dateString)
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    })
  } catch {
    return '未知'
  }
}

// 自定义进度条颜色
const customColors = [
  { color: '#f56c6c', percentage: 20 },
  { color: '#e6a23c', percentage: 40 },
  { color: '#5cb87a', percentage: 60 },
  { color: '#1989fa', percentage: 80 },
  { color: '#6f7ad3', percentage: 100 }
];

// 页面加载时获取用户信息
onMounted(() => {
  loadUserInfo()
})

// 简历管理相关
const goToResume = () => {
  router.push('/resume');
};

const goToEditResume = () => {
  router.push('/resume/edit');
};
</script>

<style scoped>
.user-profile {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 80px);
}

.profile-card {
  max-width: 1100px;
  margin: 0 auto;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
}

.title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.avatar-section {
  text-align: center;
  margin-bottom: 30px;
  padding: 20px 0;
}

.avatar-section :deep(.el-avatar) {
  border: 4px solid #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  image-rendering: -webkit-optimize-contrast; /* 提高图像渲染质量 */
  image-rendering: crisp-edges; /* 提高图像边缘清晰度 */
}

.avatar-section :deep(.el-avatar):hover {
  transform: scale(1.05);
}

.user-stats {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.user-stats h2 {
  margin-top: 0;
  margin-bottom: 20px;
  color: #303133;
  font-size: 18px;
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 10px;
}

.user-stats :deep(.el-descriptions__label) {
  font-weight: 600;
}

.security-section {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.security-section h2 {
  margin-bottom: 15px;
  color: #303133;
  font-size: 18px;
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 10px;
}

.security-tips {
  margin-top: 5px;
}

.security-actions {
  display: flex;
  gap: 15px;
  margin-top: 20px;
}

.security-actions .el-button {
  width: 140px;
}

.avatar-uploader {
  text-align: center;
}

.avatar-uploader .avatar {
  width: 150px;
  height: 150px;
  display: block;
  margin: 0 auto;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-uploader .el-upload {
  border: 2px dashed #d9d9d9;
  border-radius: 50%;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 150px;
  height: 150px;
  margin: 0 auto;
  transition: all 0.3s;
}

.avatar-uploader .el-upload:hover {
  border-color: #409eff;
  background-color: rgba(64, 158, 255, 0.05);
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 150px;
  height: 150px;
  line-height: 150px;
  text-align: center;
}

.upload-hint {
  text-align: center;
  color: #606266;
  margin-top: 10px;
  font-size: 14px;
}

.dialog-footer {
  text-align: right;
  margin-top: 15px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}

:deep(.el-divider__text) {
  font-weight: 600;
  color: #409eff;
}

:deep(.el-alert) {
  margin-bottom: 20px;
}

.quality-selector {
  margin-top: 15px;
  padding: 0 10px;
}

.quality-selector span {
  display: block;
  margin-bottom: 5px;
  font-size: 14px;
  color: #606266;
}

@media (max-width: 768px) {
  .profile-card {
    margin: 0;
    box-shadow: none;
  }
  
  .avatar-section, .user-stats, .security-section {
    margin-bottom: 15px;
  }
  
  .security-actions {
    flex-direction: column;
  }
  
  .security-actions .el-button {
    width: 100%;
    margin-bottom: 10px;
  }
}

.clickable-avatar {
  cursor: pointer;
  transition: transform 0.2s;
}

.clickable-avatar:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

.avatar-actions {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 15px;
}

.view-avatar-container {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.view-avatar-controls {
  margin-bottom: 15px;
}

.view-avatar-wrapper {
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  max-height: 70vh;
}

.view-avatar-image {
  max-width: 100%;
  max-height: 70vh;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  object-fit: contain;
  transition: transform 0.3s ease;
}

.info-section {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 10px;
}

.section-header h2 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.info-display, .info-edit {
  transition: all 0.3s ease;
}

.info-edit {
  animation: fadeIn 0.3s;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

.security-buttons {
  display: flex;
  gap: 15px;
}

/* 统一调整按钮字体大小 */
:deep(.el-button) {
  font-size: 16px !important;
}

:deep(.el-button--small) {
  font-size: 14px !important;
}

:deep(.el-button--large) {
  font-size: 16px !important;
  padding: 12px 20px;
}

/* 修改其他按钮大小 */
.avatar-actions .el-button {
  font-size: 16px !important;
  padding: 12px 20px;
}

.info-edit .el-button {
  font-size: 16px !important;
  padding: 12px 20px;
}

.section-header .el-button {
  font-size: 16px !important;
  padding: 12px 20px;
}

@media (max-width: 768px) {
  .security-buttons {
    flex-direction: column;
    width: 100%;
  }
  
  .security-buttons .el-button {
    width: 100%;
  }
}

.resume-section {
  margin-top: 20px;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background-color: #f5f7fa;
}

.resume-actions {
  margin-top: 15px;
  display: flex;
  gap: 10px;
}
</style> 