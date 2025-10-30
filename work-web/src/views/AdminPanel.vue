<template>
  <div class="admin-panel">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside width="250px" class="admin-sidebar">
        <div class="sidebar-header">
          <h3>管理员控制台</h3>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="admin-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="dashboard">
            <el-icon><DataBoard /></el-icon>
            <span>数据概览</span>
          </el-menu-item>
          <el-menu-item index="users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="jobs">
            <el-icon><Briefcase /></el-icon>
            <span>职位管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-main class="admin-main">
        <!-- 数据概览 -->
        <div v-if="activeMenu === 'dashboard'" class="dashboard">
          <h3>数据概览</h3>
          <el-row :gutter="20">
            <el-col :span="6">
              <el-card class="stat-card">
                <div class="stat-content">
                  <div class="stat-number">{{ stats.totalUsers }}</div>
                  <div class="stat-label">总用户数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card">
                <div class="stat-content">
                  <div class="stat-number">{{ stats.totalJobs }}</div>
                  <div class="stat-label">总职位数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card">
                <div class="stat-content">
                  <div class="stat-number">{{ stats.todayLogins }}</div>
                  <div class="stat-label">今日登录</div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <!-- 用户管理 -->
        <div v-if="activeMenu === 'users'" class="users-management">
          <h3>用户管理</h3>
          
          <!-- 搜索和操作栏 -->
          <div class="action-bar">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-input
                  v-model="searchForm.username"
                  placeholder="搜索用户名"
                  clearable
                  @keyup.enter="searchUsers"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </el-col>
              <el-col :span="6">
                <el-input
                  v-model="searchForm.email"
                  placeholder="搜索邮箱"
                  clearable
                  @keyup.enter="searchUsers"
                >
                  <template #prefix>
                    <el-icon><Message /></el-icon>
                  </template>
                </el-input>
              </el-col>
              <el-col :span="4">
                <el-select v-model="searchForm.status" placeholder="状态" clearable>
                  <el-option label="正常" :value="1" />
                  <el-option label="禁用" :value="0" />
                </el-select>
              </el-col>
              <el-col :span="8">
                <el-button type="primary" @click="searchUsers">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
                <el-button @click="resetSearch">
                  <el-icon><Refresh /></el-icon>
                  重置
                </el-button>
                <el-button type="success" @click="showAddUserDialog">
                  <el-icon><Plus /></el-icon>
                  添加用户
                </el-button>
              </el-col>
            </el-row>
          </div>

          <!-- 用户表格 -->
          <el-table :data="users" style="width: 100%" v-loading="loading">
            <el-table-column prop="userId" label="ID" width="80" />
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="accountName" label="昵称" />
            <el-table-column prop="email" label="邮箱" />
            <el-table-column prop="phone" label="电话" />
            <el-table-column prop="createTime" label="注册时间" />
            <el-table-column prop="status" label="状态" width="120">
              <template #default="scope">
                <el-switch
                  v-model="scope.row.status"
                  :active-value="1"
                  :inactive-value="0"
                  @change="updateUserStatus(scope.row, scope.row.status)"
                  active-text="正常"
                  inactive-text="禁用"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="scope">
                <el-button size="small" @click="editUser(scope.row)">编辑</el-button>
                <el-button size="small" type="danger" @click="deleteUser(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 职位管理 -->
        <div v-if="activeMenu === 'jobs'" class="jobs-management">
          <h3>职位管理</h3>
          <!-- 搜索栏 -->
          <div class="action-bar">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-input v-model="jobSearchForm.company" placeholder="搜索公司名称" clearable @keyup.enter="searchJobs">
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </el-col>
              <el-col :span="6">
                <el-input v-model="jobSearchForm.position" placeholder="搜索工作地点" clearable @keyup.enter="searchJobs">
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </el-col>
              <el-col :span="6">
                <el-input v-model="jobSearchForm.skill" placeholder="搜索技能要求" clearable @keyup.enter="searchJobs">
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </el-col>
              <el-col :span="4">
                <el-button type="primary" @click="searchJobs">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
                <el-button @click="resetJobSearch">
                  <el-icon><Refresh /></el-icon>
                  重置
                </el-button>
              </el-col>
            </el-row>
          </div>
          <el-button type="primary" @click="showAddJobDialog">新增职位</el-button>
          <el-button type="success" @click="showBulkUploadDialog" style="margin-left: 12px;">
            <el-icon><Upload /></el-icon>
            批量导入
          </el-button>
          <el-table :data="jobs" style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="address" label="网站地址" />
            <el-table-column prop="job" label="职位名称" />
            <el-table-column prop="company" label="公司名称" />
            <el-table-column prop="position" label="工作地点" />
            <el-table-column prop="degree" label="学历要求" />
            <el-table-column prop="experience" label="经验要求" />
            <el-table-column prop="skill" label="技能要求" />
            <el-table-column prop="leastSalary" label="最低薪资" />
            <el-table-column prop="highestSalary" label="最高薪资" />
            <el-table-column label="操作" width="180">
              <template #default="scope">
                <el-button size="small" @click="showEditJobDialog(scope.row)">编辑</el-button>
                <el-button size="small" type="danger" @click="deleteJob(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="pageNum"
            :page-size="pageSize"
            :total="total"
            @current-change="handleJobPageChange"
            @size-change="handleJobPageSizeChange"
            layout="total, sizes, prev, pager, next, jumper"
            style="margin-top: 20px;"
          />
          <el-dialog v-model="jobDialogVisible" :title="isEdit ? '编辑职位' : '新增职位'">
            <el-form :model="jobForm">
              <el-form-item label="网站地址"><el-input v-model="jobForm.address"/></el-form-item>
              <el-form-item label="职位名称"><el-input v-model="jobForm.job"/></el-form-item>
              <el-form-item label="公司名称"><el-input v-model="jobForm.company"/></el-form-item>
              <el-form-item label="工作地点"><el-input v-model="jobForm.position"/></el-form-item>
              <el-form-item label="学历要求"><el-input v-model="jobForm.degree"/></el-form-item>
              <el-form-item label="经验要求"><el-input v-model="jobForm.experience"/></el-form-item>
              <el-form-item label="技能要求"><el-input v-model="jobForm.skill"/></el-form-item>
              <el-form-item label="最低薪资"><el-input v-model="jobForm.leastSalary"/></el-form-item>
              <el-form-item label="最高薪资"><el-input v-model="jobForm.highestSalary"/></el-form-item>
            </el-form>
            <template #footer>
              <el-button @click="jobDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="submitJobForm">确定</el-button>
            </template>
          </el-dialog>

          <!-- 批量上传对话框 -->
          <el-dialog v-model="bulkUploadDialogVisible" title="批量导入职位" width="600px">
            <el-upload
              ref="uploadRef"
              class="upload-demo"
              drag
              :limit="1"
              :auto-upload="false"
              :on-change="handleFileChange"
              :on-exceed="handleFileExceed"
              accept=".xlsx, .xls"
            >
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">
                将文件拖到此处，或<em>点击选择文件</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  请上传.xlsx或.xls格式的Excel文件。
                </div>
              </template>
            </el-upload>
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="bulkUploadDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="handleConfirmImport" :loading="importLoading">
                  解析并导入
                </el-button>
              </span>
            </template>
          </el-dialog>
        </div>
      </el-main>
    </el-container>

    <!-- 添加/编辑用户对话框 -->
    <el-dialog
      v-model="userDialogVisible"
      :title="userDialogTitle"
      width="500px"
      @close="resetUserForm"
    >
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="userFormRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="昵称" prop="accountName">
          <el-input v-model="userForm.accountName" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!userForm.userId">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="userForm.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="userDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitUserForm" :loading="submitLoading">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  DataBoard, 
  User, 
  Briefcase, 
  Search,
  Message,
  Plus,
  Refresh,
  Upload,
  UploadFilled
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user.js'
import {
  getStatisticsService,
  getAllUsersService,
  updateUserStatusService,
  deleteUserService,
  getAllAdminsService,
  createAdminService,
  deleteAdminService,
  searchUsersService,
  createUserService,
  updateUserService,
  getAllJobsService,
  getJobsPageService,
  createJobService,
  updateJobService,
  deleteJobService,
  searchJobsService,
  updateJobsService,
  bulkInsertJobsService
} from '@/api/admin.js'
import * as XLSX from 'xlsx';

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const activeMenu = ref('dashboard')

// 统计数据
const stats = ref({
  totalUsers: 0,
  totalJobs: 0,
  todayLogins: 0,
  totalMatches: 0
})

// 用户列表
const users = ref([])
const loading = ref(false)

// 管理员列表
const admins = ref([])

// 职位列表
const jobs = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

// 系统设置
const settings = ref({
  systemName: '你职我知',
  maintenanceMode: false,
  allowRegister: true
})

// 搜索表单
const searchForm = ref({
  username: '',
  email: '',
  status: null
})

// 用户对话框相关
const userDialogVisible = ref(false)
const userDialogTitle = ref('添加用户')
const userFormRef = ref(null)
const userForm = ref({
  username: '',
  accountName: '',
  email: '',
  phone: '',
  password: '',
  status: 1
})
const userFormRules = computed(() => {
  const rules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    accountName: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
    email: [
      { required: true, message: '请输入邮箱', trigger: 'blur' },
      { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
    ],
    phone: [{ required: true, message: '请输入电话', trigger: 'blur' }],
    status: [{ required: true, message: '请选择状态', trigger: 'change' }]
  }
  
  // 只有在添加用户时才要求密码
  if (!userForm.value.userId) {
    rules.password = [{ required: true, message: '请输入密码', trigger: 'blur' }]
  }
  
  return rules
})
const submitLoading = ref(false)

// 职位对话框相关
const jobDialogVisible = ref(false)
const jobForm = ref({
  id: null,
  address: '',
  job: '',
  company: '',
  position: '',
  degree: '',
  experience: '',
  skill: '',
  leastSalary: '',
  highestSalary: ''
})
const isEdit = ref(false)

// 职位搜索表单
const jobSearchForm = ref({ company: '', position: '', skill: '' })

// 批量上传相关
const bulkUploadDialogVisible = ref(false)
const uploadRef = ref(null);
const importLoading = ref(false);
const fileToProcess = ref(null);

// 方法
const handleMenuSelect = (index) => {
  activeMenu.value = index
  if (index === 'dashboard') {
    loadStatistics()
  } else if (index === 'users') {
    loadUsers()
  } else if (index === 'admins') {
    loadAdmins()
  } else if (index === 'jobs') {
    loadJobs()
  }
}

const loadStatistics = async () => {
  try {
    const result = await getStatisticsService()
    if (result.data.code === 200) {
      stats.value = result.data.data
    } else {
      ElMessage.error('获取统计数据失败')
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('获取统计数据失败')
  }
}

const loadUsers = async () => {
  loading.value = true
  try {
    const result = await getAllUsersService()
    if (result.data.code === 200) {
      users.value = result.data.data
    } else {
      ElMessage.error('获取用户列表失败')
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const loadAdmins = async () => {
  try {
    const result = await getAllAdminsService()
    if (result.data.code === 200) {
      admins.value = result.data.data
    } else {
      ElMessage.error('获取管理员列表失败')
    }
  } catch (error) {
    console.error('获取管理员列表失败:', error)
    ElMessage.error('获取管理员列表失败')
  }
}

const loadJobs = async () => {
  loading.value = true
  try {
    const result = await getJobsPageService({ pageNum: pageNum.value, pageSize: pageSize.value })
    if (result.data.code === 200) {
      jobs.value = result.data.data.list
      total.value = result.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const editUser = (user) => {
  userDialogVisible.value = true
  userDialogTitle.value = '编辑用户'
  userForm.value = {
    userId: user.userId,
    username: user.username,
    accountName: user.accountName,
    email: user.email,
    phone: user.phone,
    password: '',
    status: user.status
  }
}

const deleteUser = async (user) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户 ${user.username} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const result = await deleteUserService(user.userId)
    if (result.data.code === 200) {
      ElMessage.success('删除用户成功')
      loadUsers() // 重新加载用户列表
    } else {
      ElMessage.error(result.data.message || '删除用户失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除用户失败:', error)
      ElMessage.error('删除用户失败')
    }
  }
}

const updateUserStatus = async (user, status) => {
  try {
    const result = await updateUserStatusService(user.userId, status)
    if (result.data.code === 200) {
      ElMessage.success('更新用户状态成功')
      loadUsers() // 重新加载用户列表
    } else {
      ElMessage.error(result.data.message || '更新用户状态失败')
    }
  } catch (error) {
    console.error('更新用户状态失败:', error)
    ElMessage.error('更新用户状态失败')
  }
}

const saveSettings = () => {
  ElMessage.success('设置保存成功')
}

const searchUsers = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.value.username) params.username = searchForm.value.username
    if (searchForm.value.email) params.email = searchForm.value.email
    if (searchForm.value.status !== null) params.status = searchForm.value.status
    
    const result = await searchUsersService(params)
    if (result.data.code === 200) {
      users.value = result.data.data
      ElMessage.success('搜索完成')
    } else {
      ElMessage.error('搜索失败')
    }
  } catch (error) {
    console.error('搜索用户失败:', error)
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.value = {
    username: '',
    email: '',
    status: null
  }
  loadUsers()
}

const handleUpdateJobs = async () => {
  try {
    await updateJobsService();
    ElMessage.success('数据更新任务已触发，请稍后刷新查看最新数据');
  } catch (e) {
    ElMessage.error('数据更新失败');
  }
}


const showAddUserDialog = () => {
  userDialogVisible.value = true
  userDialogTitle.value = '添加用户'
  resetUserForm()
}

const resetUserForm = () => {
  userForm.value = {
    username: '',
    accountName: '',
    email: '',
    phone: '',
    password: '',
    status: 1
  }
}

const submitUserForm = async () => {
  try {
    await userFormRef.value.validate()
    submitLoading.value = true
    
    if (userForm.value.userId) {
      // 编辑用户
      const { userId, ...updateData } = userForm.value
      const result = await updateUserService(userId, updateData)
      if (result.data.code === 200) {
        ElMessage.success('用户更新成功')
        userDialogVisible.value = false
        loadUsers()
      } else {
        ElMessage.error(result.data.message || '用户更新失败')
      }
    } else {
      // 添加用户
      const result = await createUserService(userForm.value)
      if (result.data.code === 200) {
        ElMessage.success('用户添加成功')
        userDialogVisible.value = false
        loadUsers()
      } else {
        ElMessage.error(result.data.message || '用户添加失败')
      }
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交用户表单失败:', error)
      ElMessage.error('操作失败')
    }
  } finally {
    submitLoading.value = false
  }
}

const showAddJobDialog = () => {
  isEdit.value = false
  jobForm.value = { id: null, address: '', job: '', company: '', position: '', degree: '', experience: '', skill: '', leastSalary: '', highestSalary: '' }
  jobDialogVisible.value = true
}

const showEditJobDialog = (row) => {
  isEdit.value = true
  jobForm.value = { ...row }
  jobDialogVisible.value = true
}

const submitJobForm = async () => {
  if (isEdit.value) {
    await updateJobService(jobForm.value)
    ElMessage.success('修改成功')
  } else {
    await createJobService(jobForm.value)
    ElMessage.success('新增成功')
  }
  jobDialogVisible.value = false
  loadJobs()
}

const deleteJob = async (row) => {
  await ElMessageBox.confirm('确定删除该职位？', '提示')
  await deleteJobService(row.id)
  ElMessage.success('删除成功')
  loadJobs()
}

const searchJobs = async () => {
  loading.value = true
  try {
    const params = {
      company: jobSearchForm.value.company,
      position: jobSearchForm.value.position,
      skill: jobSearchForm.value.skill,
      pageNum: Number(pageNum.value),
      pageSize: Number(pageSize.value)
    }
    const result = await searchJobsService(params)
    if (result.data.code === 200) {
      jobs.value = result.data.data.list
      total.value = result.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const resetJobSearch = () => {
  jobSearchForm.value = { company: '', position: '', skill: '' }
  pageNum.value = 1
  loadJobs()
}

const handleJobPageChange = (newPage) => {
  pageNum.value = Number(newPage)
  if (jobSearchForm.value.company || jobSearchForm.value.position || jobSearchForm.value.skill) {
    searchJobs()
  } else {
    loadJobs()
  }
}

const handleJobPageSizeChange = (newSize) => {
  pageSize.value = Number(newSize)
  pageNum.value = 1
  if (jobSearchForm.value.company || jobSearchForm.value.position || jobSearchForm.value.skill) {
    searchJobs()
  } else {
    loadJobs()
  }
}

const showBulkUploadDialog = () => {
  // 清空上一次的文件列表
  if (uploadRef.value) {
    uploadRef.value.clearFiles();
  }
  fileToProcess.value = null;
  bulkUploadDialogVisible.value = true
}

const handleFileChange = (file) => {
  if (file.raw) {
    const isExcel = file.raw.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' || file.raw.type === 'application/vnd.ms-excel';
    if (!isExcel) {
      ElMessage.error('上传文件只能是.xlsx或.xls格式!');
      uploadRef.value.clearFiles();
      return;
    }
    fileToProcess.value = file.raw;
  }
}

const handleFileExceed = (files) => {
  uploadRef.value.clearFiles();
  const file = files[0];
  uploadRef.value.handleStart(file);
}

const handleConfirmImport = async () => {
  if (!fileToProcess.value) {
    ElMessage.warning('请先选择一个文件');
    return;
  }

  importLoading.value = true;
  try {
    const file = fileToProcess.value;
    const data = await file.arrayBuffer();
    const workbook = XLSX.read(data, { type: 'array' });
    const firstSheetName = workbook.SheetNames[0];
    const worksheet = workbook.Sheets[firstSheetName];
    const json = XLSX.utils.sheet_to_json(worksheet);

    if (json.length === 0) {
      ElMessage.warning('Excel文件为空或格式不正确。');
      importLoading.value = false;
      return;
    }

    const columnMapping = {
      '职位': 'job',
      '公司': 'company',
      '地区': 'position',
      '职位访问地址': 'address',
      '经度': 'longitude',
      '纬度': 'latitude',
      '职位描述': 'desc',
      '学历': 'degree',
      '所需经验': 'experience',
      '技能': 'skill',
      '福利': 'warefare',
      '最低薪资': 'leastSalary',
      '最高薪资': 'highestSalary'
    };

    const mappedJson = json.map(row => {
      const newRow = {};
      for (const key in columnMapping) {
        if (row[key] !== undefined && row[key] !== null) {
          newRow[columnMapping[key]] = row[key];
        }
      }
      
      if (newRow.leastSalary) {
        newRow.leastSalary = parseInt(String(newRow.leastSalary).replace(/,/g, ''), 10) || null;
      }
      if (newRow.highestSalary) {
        newRow.highestSalary = parseInt(String(newRow.highestSalary).replace(/,/g, ''), 10) || null;
      }
      if (newRow.experience) {
        newRow.experience = parseInt(String(newRow.experience), 10) || null;
      }
      return newRow;
    });

    // 过滤掉职位描述为空的行
    const originalCount = mappedJson.length;
    const transformedJson = mappedJson.filter(row => row.desc && String(row.desc).trim() !== '');
    const finalCount = transformedJson.length;
    
    if (finalCount === 0) {
      ElMessage.warning('所有数据行都因职位描述为空而被跳过，导入中止。');
      importLoading.value = false;
      return;
    }

    if (originalCount > finalCount) {
      ElMessage.info(`${originalCount - finalCount} 条数据因职位描述为空被跳过。`);
    }

    const result = await bulkInsertJobsService(transformedJson);
    if (result.data.code === 200) {
      ElMessage.success(`成功导入 ${transformedJson.length} 条数据，后台开始进行特征处理...`);
      bulkUploadDialogVisible.value = false;
      loadJobs(); 
    } else {
      ElMessage.error(result.data.message || '数据导入失败');
    }

  } catch (error) {
    console.error("解析或导入Excel失败:", error);
    ElMessage.error('解析或导入Excel时发生错误。');
  } finally {
    importLoading.value = false;
  }
};

onMounted(() => {
  // 检查是否为管理员
  if (!userStore.userInfo || userStore.userInfo.role !== 'admin') {
    ElMessage.error('您没有管理员权限')
    router.push('/')
    return
  }
  
  // 加载初始数据
  loadStatistics()
})
</script>

<style scoped>
.admin-panel {
  height: 100vh;
  background-color: #f5f5f5;
  display: flex;
}

.admin-sidebar {
  background-color: #fff;
  border-right: 1px solid #e4e7ed;
  box-shadow: 2px 0 4px rgba(0,0,0,0.05);
  flex-shrink: 0;
}

.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid #e4e7ed;
  background: linear-gradient(135deg, #666 0%, #888 100%);
  color: white;
}

.sidebar-header h3 {
  margin: 0;
  font-weight: 600;
  text-align: center;
}

.admin-menu {
  border-right: none;
}

.admin-menu .el-menu-item {
  height: 50px;
  line-height: 50px;
  font-weight: 500;
  color: #666;
}

.admin-menu .el-menu-item:hover {
  background-color: #f5f5f5;
  color: #333;
}

.admin-menu .el-menu-item.is-active {
  background-color: #e8e8e8;
  color: #333;
  border-right: 3px solid #666;
}

.admin-main {
  padding: 20px;
  background-color: #f5f5f5;
  overflow-y: auto;
  flex: 1;
}

.dashboard h3,
.users-management h3,
.jobs-management h3 {
  margin-bottom: 20px;
  color: #303133;
  font-weight: 600;
  font-size: 18px;
}

.stat-card {
  text-align: center;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.stat-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #666;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.el-table {
  margin-top: 20px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.el-card {
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.settings .el-form {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-sidebar {
    width: 200px !important;
  }
  
  .stat-card {
    margin-bottom: 15px;
  }
}

/* 用户管理样式 */
.action-bar {
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.action-bar .el-button {
  margin-right: 10px;
}

.action-bar .el-button:last-child {
  margin-right: 0;
}

.dialog-footer {
  text-align: right;
}

.dialog-footer .el-button {
  margin-left: 10px;
}

.dialog-footer .el-button:first-child {
  margin-left: 0;
}
</style> 