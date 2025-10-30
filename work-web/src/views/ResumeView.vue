<template>
  <div class="resume-container">
    <div class="resume-header">
      <h1>我的简历</h1>
      <div class="header-actions">
        <el-button @click="forceFetchData" :icon="RefreshRight">刷新数据</el-button>
        <el-button type="primary" @click="goToEdit" v-if="hasResume">编辑简历</el-button>
        <el-button type="primary" @click="goToEdit" v-else>创建简历</el-button>
        <el-dropdown v-if="hasResume" split-button type="success" @command="handleExport">
          导出简历
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="compactPdf" :icon="ScaleToOriginal">快速PDF</el-dropdown-item>
              <el-dropdown-item command="editablePdf" :icon="Edit">优化PDF</el-dropdown-item>
              <el-dropdown-item command="latexPdf" :icon="Document" divided>LaTeX排版PDF</el-dropdown-item>
              <el-dropdown-item command="wordDoc" :icon="Files">Word文档</el-dropdown-item>
              <el-dropdown-item command="latexSource" :icon="DocumentCopy">下载LaTeX源码</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-button type="warning" @click="generateAIResume" v-if="hasResume" :icon="Promotion">AI优化</el-button>
        <el-button type="danger" @click="handleDelete" v-if="hasResume">删除简历</el-button>
      </div>
    </div>

    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>

    <div v-else class="resume-content">
      <el-card class="resume-card" ref="resumeContent">
        <template #header>
          <div class="resume-header-block resume-header-flex">
            <div class="avatar-wrapper">
              <img
                :src="resume.avatar || defaultAvatar"
                alt="头像"
                class="resume-avatar-img-square"
                v-if="resume.avatar || defaultAvatar"
              />
            </div>
            <div class="header-info-right">
              <div class="resume-name">{{ resume.name || '    ' }}</div>
              <div class="basic-info">
                <span v-if="resume.gender"><el-icon><Female v-if="resume.gender === '女'" /><Male v-else /></el-icon> {{ resume.gender }}</span>
                <span v-if="resume.age"><el-icon><User /></el-icon> {{ resume.age }}岁</span>
                <span v-if="resume.identity">{{ resume.identity }}</span>
                <span v-if="resume.city"><el-icon><Location /></el-icon> {{ resume.city }}</span>
                <span v-if="resume.education"><el-icon><School /></el-icon> {{ resume.education }}</span>
              </div>
              <div class="contact-info">
                <span v-if="resume.phone"><el-icon><Phone /></el-icon> {{ resume.phone }}</span>
                <span v-if="resume.email"><el-icon><Message /></el-icon> {{ resume.email }}</span>
              </div>
            </div>
          </div>
        </template>

        <div class="resume-section">
          <h3><el-icon><Aim /></el-icon> 求职意向</h3>
          <div class="section-content">
            <p>{{ resume.jobIntention || '    ' }}</p>
            <div v-if="resume.expectedSalary || resume.preferredLocation || resume.availability" class="detail-items">
              <span v-if="resume.expectedSalary"><strong>期望薪资：</strong>{{ resume.expectedSalary }}</span>
              <span v-if="resume.preferredLocation"><strong>工作地点：</strong>{{ resume.preferredLocation }}</span>
              <span v-if="resume.availability"><strong>到岗时间：</strong>{{ resume.availability }}</span>
            </div>
          </div>
        </div>

        <div class="resume-section">
          <h3><el-icon><School /></el-icon> 教育背景</h3>
          <div class="section-content">
            <p><strong>学历：</strong>{{ resume.education || '    ' }}</p>
            <p><strong>学校：</strong>{{ resume.school || '    ' }}</p>
            <p><strong>专业：</strong>{{ resume.major || '    ' }}</p>
            <p v-if="resume.graduationYear"><strong>毕业年份：</strong>{{ resume.graduationYear }}</p>
          </div>
        </div>

        <div class="resume-section">
          <h3><el-icon><Briefcase /></el-icon> 工作经验</h3>
          <div class="section-content pre-wrap">{{ resume.workExperience || '    ' }}</div>
        </div>

        <div class="resume-section">
          <h3><el-icon><SetUp /></el-icon> 专业技能</h3>
          <div class="section-content pre-wrap">{{ resume.skills || '    ' }}</div>
        </div>

        <div class="resume-section">
          <h3><el-icon><Collection /></el-icon> 项目经验</h3>
          <div class="section-content pre-wrap">{{ resume.projectExperience || '    ' }}</div>
        </div>

        <div class="resume-section" v-if="resume.certifications">
          <h3><el-icon><Medal /></el-icon> 证书与荣誉</h3>
          <div class="section-content pre-wrap">{{ resume.certifications }}</div>
        </div>

        <div class="resume-section" v-if="resume.languages">
          <h3><el-icon><ChatRound /></el-icon> 语言能力</h3>
          <div class="section-content pre-wrap">{{ resume.languages }}</div>
        </div>

        <div class="resume-section" v-if="resume.socialLinks || resume.hobbies">
          <h3><el-icon><More /></el-icon> 其他信息</h3>
          <div class="section-content">
            <div v-if="resume.socialLinks" class="item-section">
              <strong>社交链接：</strong>
              <div class="pre-wrap">{{ resume.socialLinks }}</div>
            </div>
            <div v-if="resume.hobbies" class="item-section">
              <strong>兴趣爱好：</strong>
              <div class="pre-wrap">{{ resume.hobbies }}</div>
            </div>
          </div>
        </div>

        <div class="resume-section">
          <h3><el-icon><User /></el-icon> 自我描述</h3>
          <div class="section-content pre-wrap">{{ resume.selfDescription || '    ' }}</div>
        </div>
      </el-card>
    </div>

    <!-- AI生成简历的弹窗 -->
    <el-dialog
      v-model="aiResumeDialogVisible"
      title="AI优化简历"
      width="80%"
      :close-on-click-modal="false"
      :destroy-on-close="true"
    >
      <template #default>
        <div class="dialog-body-content">
          <div v-if="aiResumeLoading" class="vanta-bg-container">
            <div ref="vantaRef" class="vanta-bg"></div>
            <div class="vanta-content">
              <div class="loading-text">AI正在为您生成专属简历，请稍候...</div>
            </div>
          </div>
          <div v-else>
            <!-- 其他内容 -->
            <div class="ai-options">
              <el-alert
                title="AI已根据您的简历内容生成优化版本，您可以选择需要的部分应用到您的简历。"
                type="success"
                :closable="false"
                show-icon
              />
            </div>
            
            <div v-if="aiResumeError" class="ai-error">
              <el-alert
                :title="aiResumeError"
                type="error"
                show-icon
              />
              <div class="raw-content">
                <pre>{{ aiResumeContent.rawContent }}</pre>
              </div>
            </div>
            
            <div v-else class="ai-resume-sections">
              <el-card v-if="aiResumeContent.jobIntention" class="ai-section-card">
                <template #header>
                  <div class="section-header">
                    <h3>求职意向</h3>
                    <el-checkbox v-model="selectedSections.jobIntention">应用此部分</el-checkbox>
                  </div>
                </template>
                <pre>{{ aiResumeContent.jobIntention }}</pre>
              </el-card>
              
              <el-card v-if="aiResumeContent.workExperience" class="ai-section-card">
                <template #header>
                  <div class="section-header">
                    <h3>工作经验</h3>
                    <el-checkbox v-model="selectedSections.workExperience">应用此部分</el-checkbox>
                  </div>
                </template>
                <pre>{{ aiResumeContent.workExperience }}</pre>
              </el-card>
              
              <el-card v-if="aiResumeContent.skills" class="ai-section-card">
                <template #header>
                  <div class="section-header">
                    <h3>专业技能</h3>
                    <el-checkbox v-model="selectedSections.skills">应用此部分</el-checkbox>
                  </div>
                </template>
                <pre>{{ aiResumeContent.skills }}</pre>
              </el-card>
              
              <el-card v-if="aiResumeContent.projectExperience" class="ai-section-card">
                <template #header>
                  <div class="section-header">
                    <h3>项目经验</h3>
                    <el-checkbox v-model="selectedSections.projectExperience">应用此部分</el-checkbox>
                  </div>
                </template>
                <pre>{{ aiResumeContent.projectExperience }}</pre>
              </el-card>
              
              <el-card v-if="aiResumeContent.selfDescription" class="ai-section-card">
                <template #header>
                  <div class="section-header">
                    <h3>自我描述</h3>
                    <el-checkbox v-model="selectedSections.selfDescription">应用此部分</el-checkbox>
                  </div>
                </template>
                <pre>{{ aiResumeContent.selfDescription }}</pre>
              </el-card>
            </div>
          </div>
        </div>
      </template>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="aiResumeDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="regenerateResume" :disabled="aiResumeLoading">
            重新生成
          </el-button>
          <el-button type="success" @click="applySelectedSections" :disabled="aiResumeLoading || !hasSelectedSections">
            {{ hasSelectedSections ? '应用选中内容' : '请至少选择一项' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
// 导入 Vue 相关API
import { ref, onMounted, watch, computed, nextTick, onUnmounted } from 'vue'
// 导入路由相关API
import { useRouter, useRoute } from 'vue-router'
// 导入 Element Plus 组件和图标
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import { Phone, Message, User, Female, Male, Aim, School, Briefcase, SetUp, Collection, RefreshRight, Download, Promotion, Document, Cpu, DocumentCopy, ScaleToOriginal, Files, Medal, ChatRound, More, Location, Edit } from '@element-plus/icons-vue'
// 导入简历相关API
import { getResumeInfo, deleteResume, saveResume, exportLatexResume, exportLatexSource } from '@/api/resume'
import html2pdf from 'html2pdf.js'
import { generateCustomResume } from '@/api/deepseek'
import * as THREE from 'three'
import BIRDS from 'vanta/dist/vanta.birds.min'
import defaultAvatar from '@/assets/default.png'

// 路由实例
const router = useRouter() // 用于页面跳转
const route = useRoute()   // 获取当前路由信息

// 简历数据相关
const resume = ref({}) // 当前用户的简历数据对象
const loading = ref(true) // 简历数据加载状态
const hasResume = ref(false) // 是否有简历
const resumeContent = ref(null) // 简历内容的DOM引用，用于PDF导出

// AI简历生成相关
const aiResumeDialogVisible = ref(false) // AI简历弹窗显示状态
const aiResumeLoading = ref(false) // AI简历生成加载状态
const aiResumeContent = ref({}) // AI生成的简历内容
const aiResumeError = ref('') // AI生成简历时的错误信息
const aiResumeTextRef = ref(null) // AI简历文本区域引用

// 选中的AI简历部分
const selectedSections = ref({
  jobIntention: true, // 求职意向
  workExperience: true, // 工作经验
  skills: true, // 专业技能
  projectExperience: true, // 项目经验
  selfDescription: true // 自我描述
})

// 计算属性：是否有选中的AI简历部分
const hasSelectedSections = computed(() => {
  return Object.keys(selectedSections.value).some(key => 
    selectedSections.value[key] && 
    aiResumeContent.value[key]
  )
})

// Vanta.js 动画相关引用和实例
const vantaRef = ref(null) // 动画容器DOM引用
let vantaEffect = null // 动画实例

/**
 * 监听 AI 简历加载状态，动态创建/销毁 Vanta.js 动画
 */
watch(aiResumeLoading, async (val) => {
  if (val) {
    await nextTick()
    if (!vantaEffect && vantaRef.value) {
      vantaEffect = BIRDS({
        el: vantaRef.value,
        THREE: THREE,
        mouseControls: true,
        touchControls: true,
        gyroControls: false,
        minHeight: 200.00,
        minWidth: 200.00,
        scale: 1.00,
        scaleMobile: 1.00,
        backgroundColor: 0xeceeef,
        quantity: 4.00,
        birdSize: 2.00
      })
    }
  } else {
    if (vantaEffect) {
      vantaEffect.destroy()
      vantaEffect = null
    }
  }
})

/**
 * 组件卸载时销毁 Vanta.js 动画，防止内存泄漏
 */
onUnmounted(() => {
  if (vantaEffect) {
    vantaEffect.destroy()
    vantaEffect = null
  }
})

/**
 * 组件挂载时自动获取简历数据，并检查重要项未填写提示
 */
onMounted(async () => {
  await fetchResumeData()
  // 调试：输出 sessionStorage 标志
  console.log('onMounted: resume_important_missing =', sessionStorage.getItem('resume_important_missing'))
  if (sessionStorage.getItem('resume_important_missing') === '1') {
    console.log('onMounted: 触发重要项未填写弹窗')
    ElMessage.warning('有重要项未填写，可能无法生成准确的职业推荐信息')
    sessionStorage.removeItem('resume_important_missing')
  }
})

/**
 * 监听路由变化，切换到 /resume 时重新获取简历数据并检查重要项
 */
watch(() => route.path, () => {
  if(route.path === '/resume') {
    fetchResumeData()
    // 调试：输出 sessionStorage 标志
    console.log('watch route: resume_important_missing =', sessionStorage.getItem('resume_important_missing'))
    if (sessionStorage.getItem('resume_important_missing') === '1') {
      console.log('watch route: 触发重要项未填写弹窗')
      ElMessage.warning('有重要项未填写，可能无法生成准确的职业推荐信息')
      sessionStorage.removeItem('resume_important_missing')
    }
  }
})

/**
 * 异步获取简历数据，更新页面状态
 */
const fetchResumeData = async () => {
  loading.value = true // 开始加载
  try {
    const res = await getResumeInfo() // 调用API获取简历
    console.log("获取简历响应:", res)
    
    if ((res.code === 1 || res.code === 200) && res.data) {
      resume.value = res.data // 设置简历数据
      hasResume.value = true // 标记有简历
      console.log("设置简历数据:", resume.value)
    } else {
      console.log("没有获取到简历数据，响应码:", res.code)
      hasResume.value = false // 标记无简历
    }
  } catch (error) {
    console.error('获取简历数据失败', error)
    ElMessage.error('获取简历数据失败')
    hasResume.value = false
  } finally {
    loading.value = false // 关闭加载动画
  }
}

/**
 * 跳转到简历编辑页面
 */
const goToEdit = () => {
  router.push('/resume/edit')
}

/**
 * 删除简历，弹窗确认后调用API
 */
const handleDelete = () => {
  ElMessageBox.confirm('确定要删除简历吗？删除后无法恢复', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteResume()
      console.log("删除简历响应:", res)
      
      if (res.code === 1 || res.code === 200) {
        ElMessage.success('删除成功')
        hasResume.value = false
        resume.value = {}
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    } catch (error) {
      console.error('删除简历失败', error)
      ElMessage.error('删除简历失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

/**
 * 强制刷新简历数据
 */
const forceFetchData = async () => {
  ElMessage.info('正在刷新数据...')
  // 先重置数据再重新获取
  resume.value = {}
  hasResume.value = false
  await fetchResumeData()
  ElMessage.success('数据已刷新')
}

/**
 * 处理简历导出命令，根据不同命令导出不同格式
 * @param {string} command 导出命令
 */
const handleExport = async (command) => {
  switch (command) {
    case 'compactPdf':
      exportCompactPdf()
      break
    case 'editablePdf':
      exportEditablePdf()
      break
    case 'latexPdf':
      exportLatexPdfWithFallback()
      break
    case 'latexSource':
      await exportLatexSourceCode()
      break
    case 'wordDoc':
      ElMessage.info('Word文档导出功能正在开发中...')
      break
    default:
      ElMessage.warning('未知导出命令')
  }
}

/**
 * 导出紧凑版PDF简历
 */
const exportCompactPdf = () => {
  if (!resumeContent.value) {
    ElMessage.warning('简历内容不存在')
    return
  }
  
  const loading = ElLoading.service({
    lock: true,
    text: '正在生成可编辑PDF，请稍候...',
    background: 'rgba(0, 0, 0, 0.8)',
  })
  
  try {
    // 创建用于PDF导出的临时容器
    const tempContainer = document.createElement('div')
    tempContainer.className = 'pdf-export-container'
    tempContainer.innerHTML = resumeContent.value.$el.innerHTML
    
    // 添加PDF专用样式
    tempContainer.style.cssText = `
      font-family: 'Microsoft YaHei', Arial, sans-serif;
      color: #333;
      background: white;
      padding: 20px;
      max-width: 210mm;
      margin: 0 auto;
      line-height: 1.6;
      page-break-inside: auto;
      box-sizing: border-box;
    `
    
    // 为每个section添加分页控制
    const sections = tempContainer.querySelectorAll('.resume-section')
    sections.forEach((section, index) => {
      if (index > 0) {
        section.style.pageBreakBefore = 'auto'
        section.style.breakBefore = 'auto'
      }
      section.style.pageBreakInside = 'avoid'
      section.style.breakInside = 'avoid'
      section.style.marginBottom = '20px'
    })
    
    // 隐藏不需要的元素
    const elementsToHide = tempContainer.querySelectorAll('.header-actions, .el-button, .el-card__header button')
    elementsToHide.forEach(el => el.style.display = 'none')
    
    // 优化头像显示
    const avatar = tempContainer.querySelector('.resume-avatar-img-square')
    if (avatar) {
      avatar.style.width = '92px'
      avatar.style.height = '123px'
      avatar.style.objectFit = 'cover'
    }
    
    document.body.appendChild(tempContainer)
    
    const opt = {
      margin: [15, 15, 15, 15], // top, left, bottom, right - 增加边距
      filename: `${resume.value.name}_${resume.value.jobIntention}_简历.pdf`,
      image: { type: 'jpeg', quality: 0.98 },
      html2canvas: { 
        scale: 2, 
        useCORS: true,
        allowTaint: true,
        backgroundColor: '#ffffff',
        letterRendering: true,
        logging: false
      },
      jsPDF: { 
        unit: 'mm', 
        format: 'a4', 
        orientation: 'portrait',
        compress: true,
        putOnlyUsedFonts: true
      },
      // 启用可编辑PDF功能
      enableLinks: true,
      // 添加水印
      watermark: {
        text: '职业匹配系统',
        opacity: 0.1,
        position: 'bottom-right'
      }
    }

    // 使用Promise处理导出
    html2pdf()
      .from(tempContainer)
      .set(opt)
      .save()
      .then(() => {
        // 清理临时元素
        document.body.removeChild(tempContainer)
        ElMessage.success('可编辑PDF导出成功！')
      })
      .catch((error) => {
        console.error('PDF导出失败:', error)
        document.body.removeChild(tempContainer)
        ElMessage.error('PDF导出失败，请重试')
      })
      .finally(() => {
        loading.close()
      })
  } catch (error) {
    console.error('PDF导出初始化失败:', error)
    ElMessage.error('PDF导出初始化失败')
    loading.close()
  }
}

/**
 * 智能分页检测函数，辅助PDF分页
 * @param {HTMLElement} container PDF导出容器
 * @returns {Array} 分页断点索引
 */
const calculateOptimalPageBreaks = (container) => {
  const A4_HEIGHT_MM = 297
  const MARGIN_MM = 40 // 上下边距
  const CONTENT_HEIGHT_MM = A4_HEIGHT_MM - MARGIN_MM
  const MM_TO_PX_RATIO = 3.779527559 // 1mm ≈ 3.78px at 96 DPI
  
  const sections = container.querySelectorAll('.resume-section')
  const pageBreaks = []
  
  let currentHeight = 0
  let headerHeight = 0
  
  // 计算头部高度
  const header = container.querySelector('.resume-header-block')
  if (header) {
    headerHeight = header.scrollHeight
    currentHeight = headerHeight
  }
  
  sections.forEach((section, index) => {
    const sectionHeight = section.scrollHeight
    const sectionHeightMM = sectionHeight / MM_TO_PX_RATIO
    
    // 如果当前高度加上这个section会超过页面高度，需要分页
    if (currentHeight / MM_TO_PX_RATIO + sectionHeightMM > CONTENT_HEIGHT_MM) {
      pageBreaks.push(index)
      currentHeight = sectionHeight
    } else {
      currentHeight += sectionHeight
    }
  })
  
  return pageBreaks
}

/**
 * 导出可编辑PDF简历
 */
const exportEditablePdf = () => {
  if (!resumeContent.value) {
    ElMessage.warning('简历内容不存在')
    return
  }
  
  const loading = ElLoading.service({
    lock: true,
    text: '正在生成可编辑PDF，请稍候...',
    background: 'rgba(0, 0, 0, 0.8)',
  })
  
  try {
    // 创建用于PDF导出的临时容器
    const tempContainer = document.createElement('div')
    tempContainer.className = 'pdf-export-container editable-pdf'
    tempContainer.innerHTML = resumeContent.value.$el.innerHTML
    
    // 添加PDF专用样式
    tempContainer.style.cssText = `
      font-family: 'Microsoft YaHei', 'SimSun', Arial, sans-serif;
      color: #333;
      background: white;
      padding: 25px;
      max-width: 210mm;
      margin: 0 auto;
      line-height: 1.8;
      page-break-inside: auto;
      box-sizing: border-box;
      font-size: 12px;
    `
    
    // 隐藏不需要的元素
    const elementsToHide = tempContainer.querySelectorAll('.header-actions, .el-button, .el-card__header button')
    elementsToHide.forEach(el => el.style.display = 'none')
    
    // 优化头像显示
    const avatar = tempContainer.querySelector('.resume-avatar-img-square')
    if (avatar) {
      avatar.style.width = '80px'
      avatar.style.height = '107px'
      avatar.style.objectFit = 'cover'
    }
    
    // 为每个section添加分页控制
    const sections = tempContainer.querySelectorAll('.resume-section')
    sections.forEach((section, index) => {
      if (index > 0) {
        section.style.pageBreakBefore = 'auto'
        section.style.breakBefore = 'auto'
      }
      section.style.pageBreakInside = 'avoid'
      section.style.breakInside = 'avoid'
      section.style.marginBottom = '25px'
    })
    
    document.body.appendChild(tempContainer)
    
    const opt = {
      margin: [20, 20, 20, 20],
      filename: `${resume.value.name}_可编辑简历.pdf`,
      image: { type: 'jpeg', quality: 0.98 },
      html2canvas: { 
        scale: 2, 
        useCORS: true,
        allowTaint: true,
        backgroundColor: '#ffffff',
        letterRendering: true,
        logging: false
      },
      jsPDF: { 
        unit: 'mm', 
        format: 'a4', 
        orientation: 'portrait',
        compress: true,
        putOnlyUsedFonts: true
      },
      // 启用可编辑功能
      enableLinks: true,
      enableForms: true
    }

    // 使用Promise处理导出
    html2pdf()
      .from(tempContainer)
      .set(opt)
      .save()
      .then(() => {
        // 清理临时元素
        document.body.removeChild(tempContainer)
        ElMessage.success('可编辑PDF导出成功！支持文本选择。')
      })
      .catch((error) => {
        console.error('PDF导出失败:', error)
        document.body.removeChild(tempContainer)
        ElMessage.error('PDF导出失败，请重试')
      })
      .finally(() => {
        loading.close()
      })
  } catch (error) {
    console.error('PDF导出初始化失败:', error)
    ElMessage.error('PDF导出初始化失败')
    loading.close()
  }
}

/**
 * 导出LaTeX PDF简历，失败时可下载源码
 */
const exportLatexPdfWithFallback = async () => {
  const loading = ElLoading.service({
    lock: true,
    text: '正在生成LaTeX简历，请稍候...这可能需要10-20秒。',
    background: 'rgba(0, 0, 0, 0.8)',
  });

  try {
    await exportLatexResume(resume.value);
    ElMessage.success('LaTeX PDF简历已成功导出！');
  } catch (error) {
    console.error('LaTeX PDF导出失败:', error);
    // 检查错误响应中是否包含tex源码
    if (error.response && error.response.data) {
      const data = error.response.data;
      if (typeof data === 'string' && data.includes('\\documentclass')) {
        ElMessageBox.confirm(
          '在线编译失败，但已成功生成.tex源码。是否下载源码文件，使用Overleaf等本地或在线编辑器手动编译？',
          '编译失败',
          {
            confirmButtonText: '下载.tex文件',
            cancelButtonText: '取消',
            type: 'warning',
          }
        ).then(() => {
          exportLatexSourceCode(data);
        }).catch(() => {
          ElMessage.info('已取消下载。');
        });
        return; // 阻止下方的通用错误提示
      }
    }
    // 如果没有源码，显示通用失败信息
    ElMessage.error('无法生成LaTeX PDF。请稍后重试或联系管理员。');
  } finally {
    loading.close();
  }
};

/**
 * 导出LaTeX源码文件
 * @param {string|null} content 可选，直接传入源码内容
 */
const exportLatexSourceCode = async (content = null) => {
  try {
    // 1. 获取 LaTeX 源码内容
    const texContent = content || await exportLatexSource(resume.value.id)
    // 2. 创建一个 Blob 对象，类型为文本
    const blob = new Blob([texContent], { type: 'text/plain;charset=utf-8' })
    // 3. 生成一个临时下载链接
    const url = window.URL.createObjectURL(blob)
    // 4. 创建一个隐藏的 a 标签用于下载
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `${resume.value.name}_resume.tex`)
    document.body.appendChild(link)
    // 5. 触发点击，开始下载
    link.click()
    // 6. 下载后移除 a 标签
    document.body.removeChild(link)
    // 7. 释放临时链接资源
    window.URL.revokeObjectURL(url)
    // 8. 弹出成功提示
    ElMessage.success('LaTeX源码文件已下载')
  } catch (error) {
    // 失败时弹出错误提示
    ElMessage.error('下载LaTeX源码失败')
    console.error('下载源码失败:', error)
  }
}

/**
 * 生成AI优化简历，弹窗展示
 */
const generateAIResume = async () => {
  aiResumeDialogVisible.value = true // 显示AI弹窗
  aiResumeLoading.value = true // 开始加载动画
  aiResumeContent.value = {} // 清空AI内容
  aiResumeError.value = '' // 清空错误
  
  // 重置选择
  Object.keys(selectedSections.value).forEach(key => {
    selectedSections.value[key] = true
  })
  
  try {
    const content = await generateCustomResume(resume.value)
    console.log('AI返回的数据:', content) // 调试输出
    
    // 检查是否返回错误
    if (content.error) {
      aiResumeError.value = content.error
      aiResumeContent.value = content
    } else {
      aiResumeContent.value = content
      aiResumeError.value = ''
      
      // 调试输出
      console.log('AI内容已设置:', aiResumeContent.value)
      console.log('任何选择的部分?', hasSelectedSections.value)
    }
  } catch (error) {
    console.error('生成AI简历失败:', error)
    aiResumeError.value = error.message || 'AI简历生成失败'
  } finally {
    aiResumeLoading.value = false // 关闭加载动画
  }
}

/**
 * 重新生成AI简历
 */
const regenerateResume = () => {
  generateAIResume()
}

/**
 * 应用选中的AI简历部分到当前简历
 */
const applySelectedSections = async () => {
  // 检查是否有选中的部分
  if (!hasSelectedSections.value) {
    ElMessage.warning('请至少选择一个部分应用')
    return
  }

  // 检查是否有错误
  if (aiResumeError.value) {
    ElMessage.warning('有错误发生，无法应用内容')
    return
  }
  
  console.log('开始应用选中内容，当前选中状态:', selectedSections.value)
  console.log('AI生成内容:', aiResumeContent.value)
  
  try {
    // 创建新简历对象，仅更新选中的部分
    const updatedResume = { ...resume.value }
    
    // 更新选中的部分
    let hasUpdated = false
    Object.keys(selectedSections.value).forEach(key => {
      if (selectedSections.value[key] && aiResumeContent.value[key]) {
        updatedResume[key] = aiResumeContent.value[key]
        hasUpdated = true
        console.log(`更新字段 ${key}:`, updatedResume[key])
      }
    })
    
    if (!hasUpdated) {
      ElMessage.warning('没有找到可应用的内容')
      return
    }
    
    // 保存更新后的简历
    console.log('保存更新后的简历:', updatedResume)
    const res = await saveResume(updatedResume)
    console.log('保存响应:', res)
    
    if (res.code === 1 || res.code === 200) {
      ElMessage.success('应用成功')
      await fetchResumeData() // 重新加载数据
      aiResumeDialogVisible.value = false
    } else {
      ElMessage.error(res.msg || '应用失败')
    }
  } catch (error) {
    console.error('应用AI简历失败:', error)
    ElMessage.error('应用失败')
  }
}
</script>

<style>
/* 打印样式 - 需要全局生效 */
.print-resume {
  font-family: Arial, sans-serif;
  color: #333;
  background-color: white;
  box-shadow: none;
  border: none;
  position: relative;
}

/* PDF导出专用样式 */
.pdf-export-container {
  font-family: 'Microsoft YaHei', Arial, sans-serif !important;
  color: #333 !important;
  background: white !important;
  padding: 20px !important;
  max-width: 210mm !important;
  margin: 0 auto !important;
  line-height: 1.6 !important;
  page-break-inside: auto !important;
  box-sizing: border-box !important;
}

.pdf-export-container .resume-section {
  margin-bottom: 20px !important;
  page-break-inside: avoid !important;
  break-inside: avoid !important;
}

.pdf-export-container .resume-section h3 {
  margin-top: 15px !important;
  margin-bottom: 10px !important;
  padding-bottom: 8px !important;
  border-bottom: 2px solid #e0e7ef !important;
  color: #2c3e50 !important;
  font-size: 16px !important;
  font-weight: 600 !important;
}

.pdf-export-container .resume-header-block {
  margin-bottom: 25px !important;
  page-break-inside: avoid !important;
  break-inside: avoid !important;
}

.pdf-export-container .avatar-wrapper {
  width: 100px !important;
  height: 133px !important;
}

.pdf-export-container .resume-avatar-img-square {
  width: 92px !important;
  height: 123px !important;
}

.pdf-export-container .resume-name {
  font-size: 24px !important;
  margin-bottom: 12px !important;
}

.pdf-export-container .basic-info,
.pdf-export-container .contact-info {
  font-size: 12px !important;
  gap: 12px !important;
  margin-bottom: 8px !important;
}

.pdf-export-container .basic-info span,
.pdf-export-container .contact-info span {
  padding: 2px 8px !important;
  font-size: 11px !important;
}

.pdf-export-container .section-content {
  padding: 0 8px !important;
  font-size: 12px !important;
  line-height: 1.5 !important;
}

.pdf-export-container .section-content p {
  margin: 6px 0 !important;
}

.pdf-export-container .pre-wrap {
  white-space: pre-wrap !important;
  font-size: 11px !important;
  line-height: 1.4 !important;
}

/* 强制分页控制 */
.pdf-export-container .resume-section:nth-child(3) {
  page-break-before: auto !important;
  break-before: auto !important;
}

/* 确保内容不会在页面中间断开 */
.pdf-export-container .resume-header-block,
.pdf-export-container .resume-section {
  page-break-inside: avoid !important;
  break-inside: avoid !important;
}

/* 高级可编辑PDF样式 */
.pdf-export-container.advanced-editable {
  font-size: 11px !important;
  line-height: 1.7 !important;
  padding: 30px !important;
}

.pdf-export-container.advanced-editable .resume-section {
  margin-bottom: 30px !important;
  page-break-inside: avoid !important;
  break-inside: avoid !important;
}

.pdf-export-container.advanced-editable .resume-section h3 {
  font-size: 14px !important;
  margin-bottom: 12px !important;
  padding-bottom: 10px !important;
  border-bottom: 2px solid #2c3e50 !important;
  color: #2c3e50 !important;
  font-weight: 700 !important;
}

.pdf-export-container.advanced-editable .resume-name {
  font-size: 20px !important;
  margin-bottom: 15px !important;
}

.pdf-export-container.advanced-editable .basic-info,
.pdf-export-container.advanced-editable .contact-info {
  font-size: 10px !important;
  gap: 15px !important;
  margin-bottom: 10px !important;
}

.pdf-export-container.advanced-editable .basic-info span,
.pdf-export-container.advanced-editable .contact-info span {
  padding: 3px 10px !important;
  font-size: 9px !important;
  background: #f8f9fa !important;
  border: 1px solid #e9ecef !important;
}

.pdf-export-container.advanced-editable .section-content {
  padding: 0 10px !important;
  font-size: 10px !important;
  line-height: 1.6 !important;
}

.pdf-export-container.advanced-editable .section-content p {
  margin: 8px 0 !important;
}

.pdf-export-container.advanced-editable .pre-wrap {
  white-space: pre-wrap !important;
  font-size: 9px !important;
  line-height: 1.5 !important;
  background: #f8f9fa !important;
  padding: 8px !important;
  border-radius: 4px !important;
  border-left: 3px solid #2c3e50 !important;
}

/* 可编辑字段样式 */
[data-editable="true"] {
  position: relative !important;
}

[data-editable="true"]:hover {
  background-color: rgba(44, 62, 80, 0.05) !important;
}

/* 智能分页优化 */
@media print {
  .pdf-export-container.advanced-editable .resume-section {
    orphans: 3 !important;
    widows: 3 !important;
  }
  
  .pdf-export-container.advanced-editable .resume-header-block {
    page-break-after: avoid !important;
    break-after: avoid !important;
  }
}

/* 紧凑版PDF样式 */
.print-resume.compact {
  font-size: 90%;
  line-height: 1.3;
}

.print-resume.compact h2 {
  margin-top: 5px;
  margin-bottom: 8px;
}

.print-resume.compact h3 {
  margin-top: 10px;
  margin-bottom: 5px;
  padding-bottom: 5px;
}

.print-resume.compact .section-content {
  margin-bottom: 8px;
}

.print-resume.compact .basic-info {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 10px;
}

.print-resume.compact p {
  margin: 5px 0;
}

/* 水印样式 */
.print-resume::after {
  content: "职业匹配系统";
  position: absolute;
  bottom: 10mm;
  right: 10mm;
  opacity: 0.1;
  font-size: 24px;
  transform: rotate(-45deg);
  z-index: 1;
}

.print-resume__footer {
  position: absolute;
  bottom: 5mm;
  left: 0;
  right: 0;
  text-align: center;
  font-size: 10px;
  color: #999;
}

.print-resume h1, 
.print-resume h2, 
.print-resume h3 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.print-resume .section {
  margin-bottom: 15px;
}

.print-resume .header-actions, 
.print-resume .el-button, 
.print-resume .el-card__header button {
  display: none !important;
}

.print-resume .el-card {
  border: none;
  box-shadow: none;
}

.print-resume .el-card__body {
  padding: 10px 0;
}

/* 简历风格头像与头部信息 */
.resume-header-block.resume-header-flex {
  display: flex;
  align-items: center;
  gap: 32px;
  padding: 16px 0 24px 0;
}

.avatar-wrapper {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  /* 标准大头照比例 4:3 */
  width: 120px;
  height: 160px;
  background: linear-gradient(135deg, #f5f7fa 60%, #e0e7ef 100%);
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
  border: 2.5px solid #b3c6e0;
  overflow: hidden;
}

.resume-avatar-img-square {
  width: 112px;
  height: 150px;
  object-fit: cover;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.10);
  border: 2px solid #fff;
  background: #fff;
}

.header-info-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 0;
}

.resume-name {
  font-size: 2.1rem;
  font-weight: 700;
  color: #222;
  margin-bottom: 10px;
  letter-spacing: 2px;
}

.basic-info {
  display: flex;
  flex-wrap: wrap;
  gap: 18px 32px;
  font-size: 1.08rem;
  color: #888;
  margin-bottom: 8px;
  align-items: center;
}

.basic-info span {
  display: flex;
  align-items: center;
  gap: 6px;
  background: #f5f7fa;
  border-radius: 6px;
  padding: 3px 12px;
  min-width: 0;
}

.contact-info {
  display: flex;
  gap: 18px;
  font-size: 1.08rem;
  color: #555;
  align-items: center;
}

.contact-info span {
  display: flex;
  align-items: center;
  gap: 6px;
  background: #f5f7fa;
  border-radius: 6px;
  padding: 3px 12px;
  min-width: 0;
}

@media (max-width: 600px) {
  .resume-header-block.resume-header-flex {
    flex-direction: column;
    align-items: flex-start;
    gap: 18px;
  }
  .avatar-wrapper {
    width: 72px;
    height: 96px;
  }
  .resume-avatar-img-square {
    width: 66px;
    height: 88px;
  }
  .resume-name {
    font-size: 1.3rem;
  }
}
</style>

<style scoped>
.resume-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.resume-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.loading-container {
  padding: 20px;
}

.empty-resume {
  padding: 40px;
  text-align: center;
}

.resume-card {
  margin-bottom: 20px;
}

.resume-title {
  display: flex;
  flex-direction: column;
}

.basic-info {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-top: 10px;
}

.basic-info span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.resume-section {
  margin-bottom: 20px;
}

.resume-section h3 {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
  margin-bottom: 10px;
}

.section-content {
  padding: 0 10px;
}

.pre-wrap {
  white-space: pre-wrap;
}

.detail-items {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  margin-top: 10px;
}

.detail-items span {
  background-color: #f5f7fa;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 0.9em;
}

.item-section {
  margin-bottom: 10px;
}

.item-section strong {
  display: block;
  margin-bottom: 5px;
  color: #606266;
}

/* AI简历样式 */
.ai-resume-loading {
  text-align: center;
  padding: 20px;
}

.loading-text {
  margin-top: 20px;
  font-size: 16px;
  color: #909399;
}

.ai-options {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.ai-error {
  margin-bottom: 20px;
}

.raw-content {
  margin-top: 10px;
  background-color: #f5f5f5;
  border-radius: 4px;
  padding: 15px;
  max-height: 300px;
  overflow-y: auto;
}

.ai-resume-sections {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.ai-section-card {
  width: calc(50% - 10px);
  margin-bottom: 15px;
  transition: all 0.3s;
}

@media (max-width: 768px) {
  .ai-section-card {
    width: 100%;
  }
}

.ai-section-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-header h3 {
  margin: 0;
  font-size: 16px;
  color: #303133;
}

.ai-section-card pre {
  white-space: pre-wrap;
  font-family: 'Arial', sans-serif;
  margin: 0;
  line-height: 1.6;
  font-size: 14px;
  padding: 10px;
  color: #606266;
  max-height: 200px;
  overflow-y: auto;
}

.el-dialog__body {
  position: relative !important;
  min-height: 500px;
  padding: 0 !important;
}
.dialog-body-content {
  position: relative;
  width: 100%;
  min-height: 500px;
}
.vanta-bg-container {
  position: absolute;
  inset: 0;
  width: 100%; height: 100%;
  z-index: 10;
  overflow: hidden;
}
.vanta-bg {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  width: 100%; height: 100%;
  z-index: 1;
}
.vanta-content {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  pointer-events: none;
}
.vanta-content .loading-text {
  font-size: 22px;
  color: #888;
  margin-bottom: 20px;
  pointer-events: auto;
}
</style> 