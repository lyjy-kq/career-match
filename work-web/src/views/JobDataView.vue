<template>
  <!-- 职位数据展示主容器 -->
  <div class="job-data-container">
    <div class="job-main">
      <!-- 左侧职位列表区域 -->
      <div class="job-list-section">
        <!-- 职位列表头部：标题和筛选条件 -->
        <div class="job-list-header">
          <h1>岗位信息列表</h1>
          <!-- 筛选条件栏 -->
          <div class="filter-bar">
            <!-- 岗位名称搜索框 -->
            <el-input v-model="filters.job" placeholder="岗位" clearable style="width: 180px; margin-right: 12px;" @keyup.enter="handleFilter"/>
            <!-- 公司名称搜索框 -->
            <el-input v-model="filters.company" placeholder="公司" clearable style="width: 180px; margin-right: 12px;" @keyup.enter="handleFilter"/>
            <!-- 职位描述搜索框 -->
            <el-input v-model="filters.desc" placeholder="描述" clearable style="width: 220px; margin-right: 12px;" @keyup.enter="handleFilter"/>
            <!-- 城市选择下拉框 -->
            <el-select v-model="filters.city" placeholder="城市" clearable style="width: 150px; margin-right: 12px;">
              <el-option v-for="city in cityOptions" :key="city" :label="city" :value="city"/>
            </el-select>
            <!-- 学历要求选择下拉框 -->
            <el-select v-model="filters.degree" placeholder="学历" clearable style="width: 120px; margin-right: 12px;">
              <el-option label="不限" value=""/>
              <el-option label="本科" value="本科"/>
              <el-option label="大专" value="大专"/>
              <el-option label="中专/中技" value="中专/中技"/>
              <el-option label="学历不限" value="学历不限"/>
            </el-select>
            <!-- 工作经验选择下拉框 -->
            <el-select v-model="filters.experience" placeholder="经验" clearable style="width: 120px; margin-right: 12px;">
              <el-option label="不限" :value="0"/>
              <el-option label="1年" :value="1"/>
              <el-option label="3年" :value="3"/>
              <el-option label="5年" :value="5"/>
            </el-select>
            <!-- 筛选按钮 -->
            <el-button type="primary" @click="handleFilter">筛选</el-button>
            <!-- 重置筛选条件按钮 -->
            <el-button @click="resetFilter">重置</el-button>
            <!-- 薪资范围筛选行 -->
            <div class="salary-row">
              <!-- 最低薪资输入框 -->
              <el-input-number v-model="filters.minSalary" :min="0" :max="100000" placeholder="最低薪资" style="width: 200px; margin-right: 16px;" />
              <span style="margin: 0 8px; font-weight: bold;">-</span>
              <!-- 最高薪资输入框 -->
              <el-input-number v-model="filters.maxSalary" :min="0" :max="100000" placeholder="最高薪资" style="width: 200px; margin-right: 0;" />
            </div>
          </div>
        </div>
        <!-- 职位列表主体区域 -->
        <div class="job-list">
          <!-- 职位卡片容器 -->
          <div class="cards-container">
            <!-- 职位卡片：遍历显示所有职位 -->
            <div
              v-for="job in jobs"
              :key="job.id"
              class="job-card"
              @click="selectJob(job)"
              :class="{ selected: selectedJob && selectedJob.id === job.id }"
            >
              <!-- 职位标题行：职位名称和薪资 -->
              <div class="job-title-row">
                <span class="job-title">{{ job.job }}</span>
                <!-- 薪资显示：将薪资除以1000显示为K单位 -->
                <span class="job-salary">{{ job.leastSalary / 1000 }}-{{ job.highestSalary / 1000 }}K</span>
              </div>
              <!-- 职位元信息：经验、学历、公司、地点 -->
              <div class="job-meta">
                <span>{{ job.experience ? job.experience + '年' : '经验不限' }}</span>
                <span>{{ job.degree || '学历不限' }}</span>
                <span>{{ job.company }}</span>
                <span>{{ job.position }}</span>
              </div>
            </div>
          </div>
          <!-- 分页组件 -->
          <div class="pagination">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="total"
              :page-size="pageSize"
              :current-page="page"
              @current-change="handlePageChange"
            />
          </div>
        </div>
      </div>
      <!-- 右侧职位详情区域：仅在有选中职位时显示 -->
      <div class="job-detail-section" v-if="selectedJob">
        <div class="job-detail">
          <!-- 职位详情标题和薪资 -->
          <h2>
            {{ selectedJob.job }}
            <span class="job-salary">{{ selectedJob.leastSalary / 1000 }}-{{ selectedJob.highestSalary / 1000 }}K</span>
          </h2>
          <!-- 职位详情元信息 -->
          <div class="job-detail-meta">
            <span>{{ selectedJob.company }}</span>
            <span>{{ selectedJob.position }}</span>
            <span>{{ selectedJob.experience ? selectedJob.experience + '年' : '经验不限' }}</span>
            <span>{{ selectedJob.degree || '学历不限' }}</span>
          </div>
          <!-- 职位描述区域 -->
          <div class="job-desc">
            <h3>职位描述</h3>
            <pre>{{ selectedJob.desc }}</pre>
          </div>
          <!-- 技能要求区域：将技能字符串分割为标签显示 -->
          <div class="job-skill">
            <h3>技能要求</h3>
            <span v-for="skill in (selectedJob.skill || '').split(',')" :key="skill" class="job-skill-tag">{{ skill }}</span>
          </div>
          <!-- 福利待遇区域：将福利字符串分割为标签显示 -->
          <div class="job-warefare">
            <h3>福利待遇</h3>
            <span v-for="w in (selectedJob.warefare || '').split(',')" :key="w" class="job-warefare-tag">{{ w }}</span>
          </div>
          <!-- 跳转到原招聘网站链接 -->
          <div class="job-link">
            <a :href="formatJobUrl(selectedJob.address)" target="_blank" style="text-decoration: none;">
              <el-button
                type="primary"
                class="go-job-btn"
                style="margin-top: 8px;"
              >
                <i class="el-icon-link" style="margin-right: 6px;"></i>
                点击前往原招聘网站
              </el-button>
            </a>
          </div>
          <!-- 生成分析报告按钮 -->
          <div style="margin-top: 24px;">
            <el-button type="success" @click="generateAnalysis">生成分析报告</el-button>
          </div>
        </div>
      </div>
    </div>
    <!-- 分析报告对话框 -->
    <el-dialog v-model="analysisVisible" title="岗位差距分析报告" width="700px">
      <!-- 加载状态显示 -->
      <div v-if="analysisLoading" style="text-align:center;padding:40px 0;">
        <el-icon><Loading /></el-icon>
        <span style="margin-left:12px;">AI正在生成分析报告，请稍候...</span>
      </div>
      <!-- 错误状态显示 -->
      <div v-else-if="analysisError" style="color:#f56c6c;text-align:center;">{{ analysisError }}</div>
      <!-- 分析报告内容显示 -->
      <div v-else>
        <!-- 将Markdown格式的报告转换为HTML显示 -->
        <div v-html="htmlReport" style="background:#fafbfc;padding:18px 16px;border-radius:8px;margin-bottom:18px;"></div>
        <!-- 下载Markdown文件按钮 -->
        <el-button @click="downloadMarkdown">下载为Markdown</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
// 导入Vue 3的响应式API
import { ref, onMounted } from 'vue'
// 导入职位相关的API函数
import { getJobList } from '@/api/job'
// 导入Element Plus的消息提示组件
import { ElMessage } from 'element-plus'
// 导入Pinia状态管理store
import { useStore } from '@/stores/index.js'
// 导入AI分析相关的API函数
import { analyzeJobAndResume } from '@/api/deepseek.js'
// 导入Markdown解析器
import MarkdownIt from 'markdown-it'

// 获取全局状态管理store实例
const store = useStore()
// 创建Markdown解析器实例
const md = new MarkdownIt()

// 响应式数据定义

// 职位列表数据
const jobs = ref([])
// 当前选中的职位
const selectedJob = ref(null)
// 当前页码
const page = ref(1)
// 每页显示的职位数量
const pageSize = ref(10)
// 总职位数量
const total = ref(0)

// 筛选条件对象
const filters = ref({
  job: '',           // 职位名称
  company: '',       // 公司名称
  desc: '',          // 职位描述
  city: '',          // 城市
  degree: '',        // 学历要求
  experience: null,  // 工作经验
  minSalary: null,   // 最低薪资
  maxSalary: null    // 最高薪资
})

// 城市选项列表
const cityOptions = ['武汉', '深圳', '上海', '北京', '广州', '杭州', '南京', '成都', '西安', '苏州', '重庆', '天津', '长沙', '郑州', '青岛', '合肥', '福州', '厦门', '济南', '大连', '宁波', '无锡', '佛山', '东莞', '昆明', '南昌', '南宁', '哈尔滨', '长春', '石家庄', '太原', '贵阳', '兰州', '海口', '呼和浩特', '乌鲁木齐', '其他']

// 分析报告相关的响应式数据
const analysisVisible = ref(false)    // 控制分析报告对话框显示
const analysisLoading = ref(false)    // 控制分析报告加载状态
const analysisError = ref('')         // 分析报告错误信息
const analysisReport = ref('')        // 原始分析报告内容（Markdown格式）
const htmlReport = ref('')            // 转换后的HTML格式报告

/**
 * 生成职位分析报告
 * 调用AI接口分析用户简历与选中职位的匹配度
 */
const generateAnalysis = async () => {
  // 检查是否有简历信息
  if (!store.matchJobInfo) {
    ElMessage.warning('请先在岗位匹配页面生成并保存简历内容！')
    return
  }
  
  // 显示对话框并设置加载状态
  analysisVisible.value = true
  analysisLoading.value = true
  analysisError.value = ''
  analysisReport.value = ''
  htmlReport.value = ''
  
  try {
    // 拼接岗位关键信息为字符串，用于AI分析
    const jobText = `岗位名称: ${selectedJob.value.job}\n公司: ${selectedJob.value.company}\n地点: ${selectedJob.value.position}\n薪资: ${selectedJob.value.leastSalary / 1000}-${selectedJob.value.highestSalary / 1000}K\n经验: ${selectedJob.value.experience ? selectedJob.value.experience + '年' : '经验不限'}\n学历: ${selectedJob.value.degree || '学历不限'}\n职位描述: ${selectedJob.value.desc}\n技能要求: ${selectedJob.value.skill}\n福利待遇: ${selectedJob.value.warefare}`;
    
    // 调用AI分析接口
    const res = await analyzeJobAndResume({ resume: store.matchJobInfo, jobDesc: jobText })
    
    // 处理分析结果
    if (res.data && res.data.success && res.data.report) {
      analysisReport.value = res.data.report
      // 将Markdown格式转换为HTML显示
      htmlReport.value = md.render(analysisReport.value)
    } else {
      analysisError.value = res.data && res.data.error ? res.data.error : '分析报告生成失败'
    }
  } catch (e) {
    analysisError.value = '分析报告生成失败，请稍后重试'
  } finally {
    // 无论成功失败都要关闭加载状态
    analysisLoading.value = false
  }
}

/**
 * 下载分析报告为Markdown文件
 * 创建Blob对象并触发浏览器下载
 */
function downloadMarkdown() {
  // 创建包含Markdown内容的Blob对象
  const blob = new Blob([analysisReport.value], { type: 'text/markdown;charset=utf-8' })
  // 创建临时URL
  const url = URL.createObjectURL(blob)
  // 创建下载链接
  const a = document.createElement('a')
  a.href = url
  a.download = '岗位分析报告.md'
  // 触发下载
  a.click()
  // 释放URL对象
  URL.revokeObjectURL(url)
}

const formatJobUrl = (url) => {
  if (url && !url.startsWith('http://') && !url.startsWith('https://')) {
    return `https://${url}`
  }
  return url
}
/**
 * 获取职位列表数据
 * 根据当前筛选条件和分页参数从后端获取职位信息
 */


const fetchJobs = async () => {
  try {
    // 构建请求参数
    const params = {
      ...filters.value,  // 展开筛选条件
      page: page.value,  // 当前页码
      size: pageSize.value // 每页数量
    }
    
    // 调用API获取职位列表
    const res = await getJobList(params)
    jobs.value = res.data.data.data
    console.log(jobs.value)
    total.value = res.data.data.total
    
    // 如果有职位数据，自动选中第一个
    if (jobs.value.length > 0) {
      selectedJob.value = jobs.value[0]
    }
  } catch (e) {
    ElMessage.error('获取岗位信息失败')
  }
}

/**
 * 选择职位
 * 更新当前选中的职位
 */
const selectJob = (job) => {
  selectedJob.value = job
}

/**
 * 处理页码变化
 * 当用户点击分页按钮时更新数据
 */
const handlePageChange = (p) => {
  page.value = p
  fetchJobs()
}

/**
 * 处理筛选条件变化
 * 应用筛选条件并重新获取数据
 */
const handleFilter = () => {
  page.value = 1  // 重置到第一页
  fetchJobs()
}

/**
 * 重置所有筛选条件
 * 清空筛选条件并重新获取数据
 */
const resetFilter = () => {
  // 重置筛选条件为初始状态
  filters.value = {
    job: '',
    company: '',
    desc: '',
    city: '',
    degree: '',
    experience: null,
    minSalary: null,
    maxSalary: null
  }
  page.value = 1  // 重置到第一页
  fetchJobs()
}

// 组件挂载时获取初始数据
onMounted(() => {
  fetchJobs()
})
</script>

<style scoped>
/* 职位数据展示主容器样式 */
.job-data-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 40px 20px;
  min-height: 100vh;
  background: #f7f9fa;
}

/* 主要内容区域：左右布局 */
.job-main {
  display: flex;
  gap: 32px;
  align-items: flex-start;
}

/* 左侧职位列表区域样式 */
.job-list-section {
  width: 35%;
  min-width: 320px;
  max-width: 480px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  padding: 24px 18px 12px 18px;
  display: flex;
  flex-direction: column;
  height: 92vh;
  overflow: hidden;
}

/* 职位列表头部样式 */
.job-list-header {
  text-align: left;
  margin-bottom: 12px;
}

/* 职位列表主体样式 */
.job-list {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

/* 职位卡片容器样式 */
.cards-container {
  flex: 1;
  overflow-y: auto;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding-right: 5px; /* 为滚动条预留空间 */
}

/* 职位卡片样式 */
.job-card {
  background: #fff;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 14px 16px;
  cursor: pointer;
  transition: box-shadow 0.2s, border-color 0.2s;
}

/* 选中和悬停状态的职位卡片样式 */
.job-card.selected, .job-card:hover {
  box-shadow: 0 4px 16px rgba(64,158,255,0.15);
  border-color: #409EFF;
}

/* 职位标题行样式 */
.job-title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 1.1em;
  font-weight: 600;
}

/* 职位标题样式 */
.job-title {
  color: #409EFF;
}

/* 薪资显示样式 */
.job-salary {
  color: #f56c6c;
  font-weight: bold;
}

/* 职位元信息样式 */
.job-meta {
  margin-top: 8px;
  color: #888;
  font-size: 0.95em;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

/* 分页组件样式 */
.pagination {
  padding: 10px 0;
  text-align: center;
}

/* 右侧职位详情区域样式 */
.job-detail-section {
  flex: 1;
  min-width: 350px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  padding: 32px 28px;
  margin-left: 0;
  height: 92vh;
  overflow-y: auto;
}

/* 职位详情元信息样式 */
.job-detail-meta {
  color: #666;
  margin-bottom: 10px;
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

/* 职位描述区域样式 */
.job-desc {
  margin: 18px 0;
  white-space: pre-wrap;
  background: #f8f8f8;
  padding: 12px;
  border-radius: 6px;
  font-size: 1em;
  color: #333;
  word-break: break-all;
  overflow-x: auto;
  max-height: 320px;
  line-height: 1.7;
  box-sizing: border-box;
}

/* 技能要求和福利待遇区域样式 */
.job-skill, .job-warefare {
  margin: 10px 0;
}

/* 技能标签和福利标签样式 */
.job-skill-tag, .job-warefare-tag {
  display: inline-block;
  background: #e6f7ff;
  color: #409EFF;
  border-radius: 4px;
  padding: 2px 8px;
  margin: 2px 6px 2px 0;
  font-size: 0.95em;
}

/* 跳转链接区域样式 */
.job-link {
  margin-top: 16px;
}

/* 跳转链接样式 */
.job-link a {
  color: #409EFF;
  text-decoration: underline;
}

/* 筛选条件栏样式 */
.filter-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 18px 12px;
  padding: 18px 0 18px 0;
}

/* 薪资范围筛选行样式 */
.salary-row {
  width: 100%;
  display: flex;
  align-items: center;
  margin-top: 12px;
  gap: 0;
}

/* 跳转到招聘网站按钮样式 */
.go-job-btn {
  background: linear-gradient(90deg, #409eff 0%, #66b1ff 100%);
  color: #fff;
  font-weight: bold;
  border: none;
  box-shadow: 0 2px 8px rgba(64,158,255,0.15);
  transition: background 0.3s, transform 0.2s, box-shadow 0.2s;
  letter-spacing: 1px;
  font-size: 1.08em;
}

/* 跳转按钮悬停效果 */
.go-job-btn:hover {
  background: linear-gradient(90deg, #66b1ff 0%, #409eff 100%);
  transform: translateY(-2px) scale(1.04);
  box-shadow: 0 4px 16px rgba(64,158,255,0.25);
}

/* 响应式设计：小屏幕适配 */
@media (max-width: 900px) {
  .job-main {
    flex-direction: column;
    gap: 20px;
  }
  .job-list-section, .job-detail-section {
    width: 100%;
    max-width: 100%;
    min-width: 0;
    height: auto;
    padding: 18px 8px;
  }
}
</style> 