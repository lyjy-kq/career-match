<template>
  <div class="user-profile">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span class="title">管理员个人信息</span>
        </div>
      </template>
      
      <el-row :gutter="30">
        <!-- 左侧：头像和基本信息 -->
        <el-col :span="8">
          <div class="avatar-section">
            <el-avatar :size="150" :src="adminInfo.avatar || defaultAvatar" @click="showViewAvatarDialog = true" class="clickable-avatar" />
            <div class="avatar-actions">
              <el-button type="primary" size="small" @click="showAvatarDialog = true" style="margin-top: 15px;">
                更换头像
              </el-button>
              <el-button type="info" size="small" @click="showViewAvatarDialog = true" style="margin-top: 15px;" v-if="adminInfo.avatar">
                查看头像
              </el-button>
            </div>
            <div class="role-badge">{{ adminInfo.role || 'admin' }}</div>
          </div>
          
          <div class="user-stats">
            <h2>账户信息</h2>
            <el-descriptions direction="vertical" :column="1" border>
              <el-descriptions-item label="管理员ID">{{ adminInfo.adminId }}</el-descriptions-item>
              <el-descriptions-item label="用户名">{{ adminInfo.username || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="账户状态">
                <el-tag :type="adminInfo.status === 1 ? 'success' : 'danger'">
                  {{ adminInfo.status === 1 ? '正常' : '禁用' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ formatDate(adminInfo.createTime) }}</el-descriptions-item>
              <el-descriptions-item label="最后登录">{{ formatDate(adminInfo.lastLoginTime) }}</el-descriptions-item>
            </el-descriptions>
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
                <el-descriptions-item label="用户名">{{ adminInfo.username || '未设置' }}</el-descriptions-item>
                <el-descriptions-item label="真实姓名">
                  <span v-if="adminInfo.realName">{{ adminInfo.realName }}</span>
                  <el-tag v-else type="info" size="small">未设置</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="邮箱">
                  <span v-if="adminInfo.email">{{ adminInfo.email }}</span>
                  <el-tag v-else type="info" size="small">未设置</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="手机号">
                  <span v-if="adminInfo.phone">{{ adminInfo.phone }}</span>
                  <el-tag v-else type="info" size="small">未设置</el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </div>
            
            <!-- 编辑模式 -->
            <div v-else class="info-edit">
              <el-form ref="formRef" :model="adminInfo" :rules="formRules" label-width="100px" status-icon>
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="adminInfo.username" disabled />
                </el-form-item>
                <el-form-item label="真实姓名" prop="realName">
                  <el-input v-model="adminInfo.realName" placeholder="请输入真实姓名" clearable>
                  </el-input>
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="adminInfo.email" placeholder="请输入邮箱地址" clearable>
                    <template #prefix>
                      <el-icon><Message /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="adminInfo.phone" placeholder="请输入手机号" clearable>
                    <template #prefix>
                      <el-icon><Phone /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="updateProfile" size="default">保存修改</el-button>
                  <el-button @click="resetForm" size="default">重置</el-button>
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
              </div>
            </div>
            
            <el-descriptions direction="vertical" :column="1" border>
              <el-descriptions-item label="密码状态">
                <el-tag type="success">已设置</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="账户状态">
                <el-tag :type="adminInfo.status === 1 ? 'success' : 'danger'">
                  {{ adminInfo.status === 1 ? '正常' : '禁用' }}
                </el-tag>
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
      <el-form ref="passwordRef" :model="passwordForm" :rules="passwordRules" label-width="100px" status-icon>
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
            :src="adminInfo.avatar || defaultAvatar" 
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, 
  ZoomIn, 
  ZoomOut, 
  RefreshRight, 
  Download,
  Message,
  Phone,
  Close,
  Edit
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user.js'
import {
  getAdminInfoService,
  updateAdminInfoService,
  changeAdminPasswordService,
  updateAdminAvatarService
} from '@/api/admin.js'

const router = useRouter()
const userStore = useUserStore()

// 默认头像
import defaultAvatar from '@/assets/default_img.jpg'

// 表单引用
const formRef = ref()
const passwordRef = ref()

// 管理员信息
const adminInfo = reactive({
  adminId: '',
  username: '',
  realName: '',
  email: '',
  phone: '',
  avatar: '',
  role: 'admin',
  status: 1,
  createTime: '',
  lastLoginTime: ''
})

// 密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 头像相关
const showAvatarDialog = ref(false)
const showPasswordDialog = ref(false)
const showViewAvatarDialog = ref(false)
const avatarUrl = ref('')
const uploadLoading = ref(false)
const passwordLoading = ref(false)
const avatarZoom = ref(1)
const viewAvatarImage = ref(null)
const avatarWrapper = ref(null)
const isEditing = ref(false)

// 表单验证规则
const formRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度为2-20个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ]
}

// 密码验证规则
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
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

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '未知'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

// 获取管理员信息
const loadAdminInfo = async () => {
  try {
    const result = await getAdminInfoService()
    if (result.data.code === 200) {
      Object.assign(adminInfo, result.data.data)
    } else {
      ElMessage.error('获取管理员信息失败')
    }
  } catch (error) {
    console.error('获取管理员信息失败:', error)
    ElMessage.error('获取管理员信息失败')
  }
}

// 更新个人信息
const updateProfile = async () => {
  try {
    await formRef.value.validate()
    
    const result = await updateAdminInfoService({
      realName: adminInfo.realName,
      email: adminInfo.email,
      phone: adminInfo.phone
    })
    
    if (result.data.code === 200) {
      ElMessage.success('个人信息更新成功')
      // 更新store中的用户信息
      userStore.setUserInfo(adminInfo)
      // 更新成功后切换回只读模式
      isEditing.value = false
    } else {
      ElMessage.error(result.data.message || '更新失败')
    }
  } catch (error) {
    console.error('更新个人信息失败:', error)
    ElMessage.error('更新失败')
  }
}

// 修改密码
const changePassword = async () => {
  try {
    await passwordRef.value.validate()
    passwordLoading.value = true
    
    const result = await changeAdminPasswordService({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    
    if (result.data.code === 200) {
      ElMessage.success('密码修改成功')
      showPasswordDialog.value = false
      resetPasswordForm()
    } else {
      ElMessage.error(result.data.message || '密码修改失败')
    }
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error('密码修改失败')
  } finally {
    passwordLoading.value = false
  }
}

// 重置表单
const resetForm = () => {
  formRef.value?.resetFields()
  loadAdminInfo() // 重新加载原始数据
}

// 重置密码表单
const resetPasswordForm = () => {
  passwordRef.value?.resetFields()
  Object.assign(passwordForm, {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  })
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
    console.log('准备上传管理员头像');
    
    const response = await updateAdminAvatarService(avatarUrl.value)
    console.log('管理员头像上传响应:', response);
    
    if (response.data.code === 200) {
      ElMessage.success('头像更新成功')
      adminInfo.avatar = avatarUrl.value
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
  if (!adminInfo.avatar) {
    ElMessage.warning('没有可下载的头像');
    return;
  }
  
  try {
    // 创建一个临时链接
    const link = document.createElement('a');
    link.href = adminInfo.avatar;
    link.download = `admin-avatar-${adminInfo.username || 'admin'}.jpg`;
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

// 切换编辑模式
const toggleEditMode = () => {
  isEditing.value = !isEditing.value
}

// 组件挂载时检查权限并加载数据
onMounted(() => {
  // 检查是否为管理员
  if (!userStore.userInfo || userStore.userInfo.role !== 'admin') {
    ElMessage.error('您没有管理员权限')
    router.push('/')
    return
  }
  
  // 加载管理员信息
  loadAdminInfo()
})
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
  image-rendering: -webkit-optimize-contrast;
  image-rendering: crisp-edges;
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

/* 管理员角色标识 */
.role-badge {
  display: inline-block;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  margin-top: 10px;
}
</style> 