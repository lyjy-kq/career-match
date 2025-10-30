<template>
  <div class="match-container">

    <div class="card">
      <h1 class="page-title">职业匹配</h1>
      <div class="filter-form">
        <el-form inline>
          <el-form-item label="工作地点">
            <MultiCitySelector
              v-model="inputLocations"
              :max-cities="5"
            />
          </el-form-item>
          <el-form-item label="最低薪资">
            <el-input v-model="minSalary" placeholder="请输入最低薪资" type="number"></el-input>
          </el-form-item>
          <el-form-item label="最高薪资">
            <el-input v-model="maxSalary" placeholder="请输入最高薪资" type="number"></el-input>
          </el-form-item>
        </el-form>
      </div>
      <div class="input-group">
        <div class="input-section">
          <textarea
              v-model="jobInfo"
              placeholder="请直接输入工作经历与技能，或上传简历文件.例如：
1. 曾参与部门业务线软件项目和项目的售前支持工作；
2. 能够撰写相关技术方案文档；
3. 可以为技术解决方案提供参考意见；       
4. 曾经负责部门业务线软件项目和产品的需求调研和需求分析工作；      
5. 有负责对客户进行需求调研，保持良好的客户关系的工作经验；"
              class="input-box"
              :style="{ height: inputHeight + 'px' }"
              @input="adjustHeight"
              rows="1"
          ></textarea>
        </div>
      </div>
      
      <!-- 操作按钮区 -->
      <div class="actions-group">
        <div class="upload-section">
          <input
              type="file"
              ref="fileInput"
              @change="handleFileUpload"
              accept=".docx,.pdf"
              style="display: none;"
          />
          <el-button 
              class="match-btn match-btn-primary"
              :loading="isUploading"
              @click="$refs.fileInput.click()"
          >
            <Upload style="width: 1em; height: 1em; margin-right: 5px;"></Upload>
            {{ isUploading ? 'AI处理中...' : '上传简历' }}
          </el-button>
          <el-button 
            class="match-btn match-btn-success"
            :loading="isUsingOnlineResume"
            @click="useOnlineResume"
          >
            使用我的在线简历
          </el-button>
          <span class="upload-tip">支持.docx, .pdf格式</span>
        </div>

        <div @click="startMatching" class="match-btn match-btn-primary match-button" :disabled="isLoading">
          <component
              :is="isLoading ? 'Loading' : 'Promotion'"
              :class="['icon', { 'is-loading': isLoading }]"
          ></component>
          <span class="button-text">{{ isLoading ? '匹配中...' : '开始匹配' }}</span>
        </div>
      </div>

      <div class="result-section">
        <div style="display: flex; justify-content: flex-end; margin-bottom: 12px;">
          <el-button class="match-btn match-btn-warning" @click="resetMatch" :disabled="isLoading">重新匹配</el-button>
        </div>
        <h3>匹配结果：</h3>
        <div v-if="isLoading" class="placeholder">
          <el-progress :percentage="progressPercent" :text-inside="true" :stroke-width="20" status="success" style="margin-bottom: 10px;"></el-progress>
          <p>{{ progressStatus }}</p>
        </div>
        <div v-else-if="results.length === 0 && !isLoading" class="placeholder">
          暂无匹配结果，快来试试吧！
        </div>
        <div class="result-container">
          <div class="result-box" v-for="result in results" :key="result.id">
            <div class="job-card" @click="showJobDetailDialog(result)">
              <div class="job-card-main">
                <div class="job-title-row">
                  <span class="job-title">{{ result.job }}</span>
                  <span class="job-salary">{{ result.leastSalary / 1000 }}-{{ result.highestSalary / 1000 }}K</span>
                </div>
                <div class="job-meta">
                  <span><el-icon><PriceTag /></el-icon> {{ result.company }}</span>
                  <span><el-icon><Location /></el-icon> {{ result.position }}</span>
                  <span><el-icon><Clock /></el-icon> {{ result.experience ? result.experience + '年' : '经验不限' }}</span>
                  <span><el-icon><CollectionTag /></el-icon> {{ result.degree || '学历不限' }}</span>
                </div>
                <div class="job-desc-preview">
                  <p>{{ result.desc }}</p>
                </div>
              </div>
              <div class="match-score-container">
                <el-progress type="dashboard" :percentage="result.match_score" :color="colors" :width="100">
                  <template #default="{ percentage }">
                    <span class="percentage-value">{{ percentage }}</span>
                    <span class="percentage-label">匹配分</span>
                  </template>
                </el-progress>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 岗位详情弹窗 -->
    <el-dialog v-model="isDetailDialogVisible" :title="selectedJobForDialog ? selectedJobForDialog.job : '岗位详情'" width="60%">
      <div v-if="selectedJobForDialog" class="job-detail">
        <h2>
          {{ selectedJobForDialog.job }}
          <span class="job-salary">{{ selectedJobForDialog.leastSalary / 1000 }}-{{ selectedJobForDialog.highestSalary / 1000 }}K</span>
        </h2>
        <div class="job-detail-meta">
          <span>{{ selectedJobForDialog.company }}</span>
          <span>{{ selectedJobForDialog.position }}</span>
          <span>{{ selectedJobForDialog.experience ? selectedJobForDialog.experience + '年' : '经验不限' }}</span>
          <span>{{ selectedJobForDialog.degree || '学历不限' }}</span>
        </div>
        <div class="job-desc">
          <h3>职位描述</h3>
          <pre>{{ selectedJobForDialog.desc }}</pre>
        </div>
        <div class="job-skill">
          <h3>技能要求</h3>
          <span v-for="skill in (selectedJobForDialog.skill || '').split(',')" :key="skill" class="job-skill-tag">{{ skill }}</span>
        </div>
        <div class="job-warefare">
          <h3>福利待遇</h3>
          <span v-for="w in (selectedJobForDialog.warefare || '').split(',')" :key="w" class="job-warefare-tag">{{ w }}</span>
        </div>
        <div class="job-link">
          <a :href="formatJobUrl(selectedJobForDialog.address)" target="_blank" style="text-decoration: none;">
            <el-button type="primary" class="go-job-btn" style="margin-top: 8px;">
              <i class="el-icon-link" style="margin-right: 6px;"></i>
              点击前往原招聘网站
            </el-button>
          </a>
        </div>
        <div class="analysis-section">
          <el-button @click="getAnalysisReport" :loading="analyzing" type="primary" style="margin-bottom: 10px;">生成分析报告</el-button>
          <div v-if="analysisReport" class="analysis-report">
            <h3>分析报告</h3>
            <pre>{{ analysisReport }}</pre>
          </div>
          <div v-if="analysisError" class="analysis-error">
            <el-alert :title="analysisError" type="error" show-icon />
          </div>
        </div>
      </div>
    </el-dialog>
    <!-- end 岗位详情弹窗 -->

    <!-- 重要项未填写自定义弹窗 -->
    <el-dialog
      v-model="showImportantDialog"
      width="700px"
      :close-on-click-modal="false"
      :show-close="true"
      class="important-dialog"
      align-center
    >
      <div class="important-dialog-content">
        您有重要项未填写，无法生成准确推荐，请问要继续生成推荐吗？
      </div>
      <template #footer>
        <div class="important-dialog-footer">
          <el-button @click="onImportantDialogContinue" type="primary">继续</el-button>
          <el-button @click="onImportantDialogCancel">取消</el-button>
          <el-button @click="onImportantDialogEdit" type="success">去填写</el-button>
        </div>
      </template>
    </el-dialog>
    <!-- end 重要项未填写自定义弹窗 -->
  </div>
</template>

<script setup>
import cityDataRaw from '../../../test-js/city.json';
import { ref, onMounted, onUnmounted, watch, nextTick } from "vue";
import { startMatchingService, getMatchingStatusService } from "@/api/match.js";
import { getJobByIdService } from "@/api/job.js";
import { getEducationService } from "@/api/charts.js";
import { processResumeWithDeepSeek } from "@/api/deepseek.js";
import { Connection, Loading, Promotion, Upload, PriceTag, Location, Clock, CollectionTag } from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { getResumeInfo } from '@/api/resume.js';
import { useRouter } from 'vue-router';
import { analyzeJobAndResume } from '@/api/deepseek.js';
import { useUserStore } from '@/stores/user.js';
import * as pdfjsLib from 'pdfjs-dist/build/pdf';
import mammoth from 'mammoth';
import { useStore } from '@/stores/index.js';
import MultiCitySelector from '@/components/MultiCitySelector.vue';

// 设置 PDF.js worker 的路径
pdfjsLib.GlobalWorkerOptions.workerSrc = '/pdf.worker.min.js';

const store = useStore();

const jobInfo = ref("");
const results = ref([]);
const isLoading = ref(false);
const inputHeight = ref(155);

const progressStatus = ref('');
const progressPercent = ref(0);
let intervalId = null;

const isUploading = ref(false);
const uploadProgress = ref(0);
const uploadStatus = ref('');
const isUsingOnlineResume = ref(false);
const router = useRouter();

// 详情弹窗
const isDetailDialogVisible = ref(false);
const selectedJobForDialog = ref(null);

const showJobDetailDialog = (job) => {
  selectedJobForDialog.value = job;
  isDetailDialogVisible.value = true;
};

const formatJobUrl = (url) => {
  if (url && !url.startsWith('http://') && !url.startsWith('https://')) {
    return `https://${url}`;
  }
  return url;
};

// 美化匹配得分的颜色
const colors = [
  { color: '#f56c6c', percentage: 60 },
  { color: '#e6a23c', percentage: 80 },
  { color: '#6f7ad3', percentage: 100 },
];

const showImportantDialog = ref(false);
let onlineResumeDataCache = null;

const importantFields = [
  'name', 'gender', 'phone', 'email',
  'education', 'school', 'major',
  'jobIntention', 'workExperience', 'skills', 'projectExperience', 'selfDescription'
];

const analyzing = ref(false);
const analysisReport = ref('');
const analysisError = ref('');

const minSalary = ref('');
const maxSalary = ref('');

const adjustHeight = () => {
  const textarea = document.querySelector('.input-box');
  if (textarea) {
    textarea.style.height = 'auto';
    textarea.style.height = (textarea.scrollHeight) + 'px';
    inputHeight.value = textarea.scrollHeight;
  }
};

const inputLocations = ref([]); // 多选
const cityOptions = ref([]);
const cityLoading = ref(false);

// city.json 扁平化处理
const allCities = cityDataRaw.city.flatMap(group => group.list.map(city => ({ code: city.code, name: city.name, pinyin: city.pinyin })));

const searchCity = (query) => {
  if (!query) {
    cityOptions.value = [];
    return;
  }
  cityLoading.value = true;
  setTimeout(() => {
    cityOptions.value = allCities.filter(city =>
      city.name.includes(query) || city.pinyin.toLowerCase().includes(query.toLowerCase())
    );
    cityLoading.value = false;
  }, 300);
};

const onLocationChange = () => {
  // 选择后清空搜索框，方便继续输入
  const selectInput = document.querySelector('.el-select .el-input__inner');
  if (selectInput) {
    selectInput.value = '';
  }
};

const startMatching = async () => {
  if (!jobInfo.value) {
    await useOnlineResume();
    // useOnlineResume会自动赋值jobInfo.value
    if (!jobInfo.value) {
      ElMessage.warning("请输入您的简历信息或上传文件，或先完善在线简历！");
      return;
    }
  }
  isLoading.value = true;
  results.value = [];
  progressPercent.value = 0;
  progressStatus.value = '正在提交任务...';
  
  // 处理多城市选择
  const locations = inputLocations.value && inputLocations.value.length > 0 
    ? inputLocations.value 
    : [];
  
  const matchPostData = {
    content: jobInfo.value,
    locations: locations,  // 新的多城市字段
    location: locations.length > 0 ? locations[0] : "不限",  // 保持向后兼容
    minSalary: minSalary.value || 0,
    maxSalary: maxSalary.value || 0,
  };
  try {
    const startResponse = await startMatchingService(matchPostData);
    console.log('后端返回：', startResponse.data);
    const requestCode = startResponse.data?.data?.requestCode;
    if (!requestCode) {
      ElMessage.error('未能获取到有效的请求ID，后端返回：' + JSON.stringify(startResponse.data));
      isLoading.value = false;
      return;
    }
    intervalId = setInterval(async () => {
      try {
        const statusResponse = await getMatchingStatusService(requestCode);
        const { code, data, message, progress } = statusResponse.data;
        if (code === 0) { // Success
          clearInterval(intervalId);
          isLoading.value = false;
          progressPercent.value = 100;
          progressStatus.value = '匹配完成！';
          const matchedScores = data || [];
          if (!Array.isArray(matchedScores) || matchedScores.length === 0) {
            ElMessage.info("没有为您匹配到合适的岗位。");
            // 匹配结果为空时也要同步到全局 store
            store.setMatchResults([]);
            return;
          }
          ElMessage.success(`成功匹配到 ${matchedScores.length} 个岗位，正在获取详情...`);
          const jobPromises = matchedScores.map(async (match) => {
            if (!match || typeof match.job_id !== 'number') return null;
            try {
              const jobDetailResponse = await getJobByIdService(match.job_id);
              if (jobDetailResponse && jobDetailResponse.data && jobDetailResponse.data.code === 200 && jobDetailResponse.data.data) {
                return { 
                  ...jobDetailResponse.data.data,
                  match_score: parseFloat(match.match_score.toFixed(2)) 
                };
              } 
            } catch (error) {
            }
          });
          const jobDetails = (await Promise.all(jobPromises)).filter(Boolean);
          results.value = jobDetails;
          // 匹配成功后存入全局 store
          store.setMatchResults(jobDetails);
          store.setMatchJobInfo(jobInfo.value);
        } else if (code === 1) {
          // 处理中
          progressPercent.value = progress || 50;
          progressStatus.value = message || 'AI正在努力匹配中...';
        } else {
          clearInterval(intervalId);
          isLoading.value = false;
          ElMessage.error(message || '匹配失败，请稍后重试');
        }
      } catch (error) {
        clearInterval(intervalId);
        isLoading.value = false;
        ElMessage.error('获取匹配状态失败，请稍后重试');
      }
    }, 1200);
  } catch (error) {
    isLoading.value = false;
    ElMessage.error('岗位匹配请求失败，请稍后重试');
  }
};

const navigateTo = (url) => {
  window.open(url, "_blank");
};

const handleFileUpload = async (event) => {
  const file = event.target.files[0];
  if (!file) {
    return;
  }
  isUploading.value = true;
  jobInfo.value = ''; // 清空之前的内容

  try {
    let text = '';
    if (file.name.endsWith('.docx') || file.name.endsWith('.doc')) {
      const arrayBuffer = await file.arrayBuffer();
      const result = await mammoth.extractRawText({ arrayBuffer });
      text = result.value;
    } else if (file.name.endsWith('.pdf')) {
      const arrayBuffer = await file.arrayBuffer();
      const pdf = await pdfjsLib.getDocument(arrayBuffer).promise;
      const numPages = pdf.numPages;
      let pdfText = '';
      for (let i = 1; i <= numPages; i++) {
        const page = await pdf.getPage(i);
        const textContent = await page.getTextContent();
        pdfText += textContent.items.map(item => item.str).join(' ');
      }
      text = pdfText;
    } else {
      ElMessage.error('不支持的文件格式，请上传 .doc, .docx 或 .pdf 文件');
      isUploading.value = false;
      return;
    }

    if (text.trim().length > 0) {
      ElMessage.info('内容提取成功，正在提交AI进行分析...');
      const analyzedText = await processResumeWithDeepSeek(text);
      jobInfo.value = analyzedText;
      ElMessage.success('简历分析完成！');
    } else {
      ElMessage.warning('未能从文件中提取有效文本内容。');
    }
    
  } catch (error) {
    console.error('文件处理或AI分析失败:', error);
    ElMessage.error('处理文件或AI分析时出错，请稍后重试。');
  } finally {
    isUploading.value = false;
    // 重置 file input
    if(event.target) {
        event.target.value = '';
    }
  }
};

const useOnlineResume = async () => {
  isUsingOnlineResume.value = true;
  try {
    const res = await getResumeInfo();
    if (res.data) {
        let resumeText = '';
        // 根据用户要求，只读取指定字段用于匹配
        const fieldsToUse = [
          'jobIntention',
          'workExperience',
          'skills',
          'projectExperience',
          'honor', // 对应"证书与荣誉"
          'selfDescription'
        ];

        for (const field of fieldsToUse) {
            const element = res.data[field];
            if (element && String(element).trim()) {
                resumeText += `${element}\n\n`;
            }
        }

        if (resumeText.trim()) {
          jobInfo.value = resumeText.trim();
          ElMessage.success('在线简历使用成功！');
        } else {
          // 如果指定字段都为空，提示用户
          ElMessage.warning('在线简历中匹配所需的关键信息（如工作经验、技能等）为空，建议您先去填写，或直接在上方文本框输入。');
        }
    } else {
        ElMessage.warning('您还没有在线简历，请先去填写');
        router.push({ name: 'ResumeEdit' });
    }
  } catch (error) {
    ElMessage.error('获取在线简历失败');
  } finally {
    isUsingOnlineResume.value = false;
  }
}

// 重要项未填写处理
const onImportantDialogContinue = () => {
  showImportantDialog.value = false;
  startMatching();
};

const onImportantDialogCancel = () => {
  showImportantDialog.value = false;
};

const onImportantDialogEdit = () => {
  showImportantDialog.value = false;
  router.push({ name: 'ResumeEdit' });
};

// 获取当前用户简历内容
async function fetchUserResumeText() {
  try {
    console.log('开始获取用户简历信息...');
    const res = await getResumeInfo();
    console.log('简历API响应:', res);
    
    if (res && res.data) {
      // 尝试多种方式获取简历内容
      let resumeText = '';
      
      if (res.data.content) {
        // 方式1：直接从content字段获取
        resumeText = res.data.content;
        console.log('从content字段获取简历内容');
      } else if (typeof res.data === 'string') {
        // 方式2：data本身就是字符串
        resumeText = res.data;
        console.log('data本身就是简历内容字符串');
      } else {
        // 方式3：组合各个字段
        console.log('组合各个字段生成简历内容');
        const fields = [
          'name', 'gender', 'phone', 'email', 'age',
          'education', 'school', 'major', 'graduationYear',
          'jobIntention', 'workExperience', 'skills', 
          'projectExperience', 'selfDescription'
        ];
        
        for (const field of fields) {
          if (res.data[field] != null && String(res.data[field]).trim()) {
            resumeText += `${field}: ${res.data[field]}\n`;
          }
        }
      }
      
      console.log('最终简历内容长度:', resumeText.length);
      if (resumeText.length > 0) {
        return resumeText;
      } else {
        console.warn('简历内容为空');
        return '';
      }
    } else {
      console.warn('简历API返回数据为空');
      return '';
    }
  } catch (e) {
    console.error('获取简历信息失败:', e);
    return '';
  }
}

async function getAnalysisReport() {
  analysisReport.value = '';
  analysisError.value = '';
  analyzing.value = true;
  
  try {
    console.log('开始生成分析报告...');
    
    // 获取简历内容
    const resumeText = await fetchUserResumeText();
    console.log('获取到的简历内容长度:', resumeText ? resumeText.length : 0);
    console.log('简历内容预览:', resumeText ? resumeText.substring(0, 200) + '...' : '空');
    
    // 获取岗位描述
    const jobDesc = selectedJobForDialog.value ? selectedJobForDialog.value.desc : '';
    console.log('获取到的岗位描述长度:', jobDesc ? jobDesc.length : 0);
    console.log('岗位描述预览:', jobDesc ? jobDesc.substring(0, 200) + '...' : '空');
    
    // 验证数据
    if (!resumeText || resumeText.trim() === '') {
      analysisError.value = '简历内容为空，请先填写简历信息';
      analyzing.value = false;
      return;
    }
    
    if (!jobDesc || jobDesc.trim() === '') {
      analysisError.value = '岗位描述为空，无法进行分析';
      analyzing.value = false;
      return;
    }
    
    console.log('开始调用分析API...');
    
    // 调用分析API
    const res = await analyzeJobAndResume({ 
      resume: resumeText, 
      jobDesc: jobDesc 
    });
    
    console.log('API响应:', res);
    
    if (res.data && res.data.success) {
      analysisReport.value = res.data.report;
      // 存到localStorage
      localStorage.setItem('analysisReport', res.data.report);
      // 跳转到分析报告页面
      router.push({ name: 'AnalysisReport' });
      return;
    } else {
      const errorMsg = res.data && res.data.error ? res.data.error : '分析失败，请稍后重试';
      analysisError.value = errorMsg;
      console.error('分析失败:', errorMsg);
    }
    
  } catch (e) {
    console.error('分析报告生成异常:', e);
    
    // 详细的错误信息处理
    if (e.response) {
      // 服务器响应了错误状态码
      console.error('错误状态码:', e.response.status);
      console.error('错误数据:', e.response.data);
      
      if (e.response.status === 401) {
        analysisError.value = '登录已过期，请重新登录';
      } else if (e.response.status === 500) {
        analysisError.value = '服务器内部错误，请稍后重试';
      } else if (e.response.data && e.response.data.message) {
        analysisError.value = `服务器错误: ${e.response.data.message}`;
      } else {
        analysisError.value = `请求失败 (${e.response.status})`;
      }
    } else if (e.request) {
      // 请求发出但没有收到响应
      console.error('无响应错误:', e.request);
      analysisError.value = '服务器无响应，请检查网络连接或后端服务状态';
    } else {
      // 请求配置出错
      console.error('请求配置错误:', e.message);
      analysisError.value = `请求配置错误: ${e.message}`;
    }
  } finally {
    analyzing.value = false;
  }
}

function resetMatch() {
  store.clearMatchData();
  results.value = [];
  jobInfo.value = '';
  // 其他相关输入也可一并重置
  inputLocations.value = [];
  minSalary.value = '';
  maxSalary.value = '';
  progressPercent.value = 0;
  progressStatus.value = '';
  // 可选：滚动到页面顶部
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

onMounted(() => {
  // 优先从全局 store 恢复匹配结果和简历内容
  if (store.matchResults && store.matchResults.length > 0) {
    results.value = store.matchResults;
  }
  if (store.matchJobInfo) {
    jobInfo.value = store.matchJobInfo;
  }
  adjustHeight();
});

onUnmounted(() => {
  if (intervalId) {
    clearInterval(intervalId);
  }
});

watch(jobInfo, async () => {
  await nextTick();
  adjustHeight();
}, { immediate: true });
</script>

<style scoped>
/* --- 全局与布局 --- */
.match-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px; /* 减小上下边距 */
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  background-color: #e6f7f2; /* 使用淡青色背景，替代灰色 */
}

.page-title {
  text-align: center;
  margin-top: 0; /* 标题移入卡片，重置上边距 */
  margin-bottom: 30px; /* 减小与下方筛选器的距离 */
  font-size: 34px;
  font-weight: 700; /* 加粗 */
  color: #34495e; /* 更深的蓝灰色 */
}

.card {
  background-color: #ffffff;
  border-radius: 20px; /* 增大了圆角 */
  padding: 40px;
  /* 增加一个彩色的顶部边框，增加活力 */
  border-top: 4px solid;
  border-image-slice: 1;
  border-image-source: linear-gradient(to right, #66b1ff, #85ce61);
  /* 更柔和、更有层次的阴影 */
  box-shadow: 0 15px 35px rgba(50, 50, 93, 0.1), 0 5px 15px rgba(0, 0, 0, 0.07);
}

/* --- 筛选区域 --- */
.filter-form {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 30px;
  padding-bottom: 30px;
  border-bottom: 1px solid #e9ecef;
  align-items: center; /* 垂直居中对齐 */
}
.filter-form .el-form {
  display: flex; /* 改为 flex */
  gap: 20px; /* 统一间距 */
  align-items: center; /* 垂直居中对齐 */
}
.filter-form .el-form-item {
  margin: 0 !important;
}

/* --- 输入区域 --- */
.input-group {
  margin-bottom: 20px; /* 减少与下方按钮组的间距 */
}

.input-section {
  flex: 1;
}

.input-box {
  width: 100%;
  padding: 15px;
  border: 1px solid #e0e6ed;
  border-radius: 12px; /* 增大了圆角 */
  font-size: 16px;
  line-height: 1.7;
  color: #333;
  resize: none;
  transition: border-color 0.3s, box-shadow 0.3s;
  background-color: #fdfdff;
}
.input-box:focus {
  outline: none;
  border-color: #409eff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.15);
}

/* --- 操作按钮区 --- */
.actions-group {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.upload-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.upload-tip {
  font-size: 14px;
  color: #909399;
}

/* --- 按钮通用样式 --- */
.match-btn {
  height: 42px;
  font-size: 16px;
  border-radius: 10px; /* 增大了圆角 */
  padding: 0 24px;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  transition: all 0.2s ease;
}
.match-btn:hover {
  transform: translateY(-2px);
}
.match-btn:disabled {
  cursor: not-allowed;
  opacity: 0.7;
}

.match-btn-primary {
  background-color: #409eff;
  color: #fff;
}
.match-btn-primary:not(.match-button):hover:not(:disabled) {
  background-color: #66b1ff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.match-btn-success {
  background-color: #67c23a;
  color: #fff;
}
.match-btn-success:hover:not(:disabled) {
  background-color: #85ce61;
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.2);
}

.match-btn-warning {
  background-color: #e6a23c;
  color: #fff;
}
.match-btn-warning:hover:not(:disabled) {
  background-color: #ebb563;
  box-shadow: 0 4px 12px rgba(230, 162, 60, 0.2);
}

/* --- "开始匹配"主按钮 --- */
.match-button {
  height: 48px;
  padding: 0 30px;
  font-size: 18px;
  color: white;
  background-image: linear-gradient(45deg, #409eff 0%, #67c23a 100%);
  transition: all 0.3s ease;
}
.match-button:hover:not(:disabled) {
  background-image: linear-gradient(45deg, #409eff 0%, #67c23a 100%);
  box-shadow: 0 7px 20px rgba(78, 158, 255, 0.35);
  transform: translateY(-3px);
}

.match-button .icon {
  width: 1.5em;
  height: 1.5em;
  margin-right: 10px;
}
.match-button .is-loading {
  animation: spin 1s linear infinite;
}
@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* --- 结果区域 --- */
.result-section h3 {
  margin-bottom: 20px;
  padding-bottom: 15px; /* 给下边框留出空间 */
  text-align: left;
  font-size: 22px;
  color: #303133;
  font-weight: 600;
  border-bottom: 2px solid #e9ecef; /* 添加下边框进行视觉分割 */
}
.placeholder {
  color: #8898aa; /* 更柔和的字体颜色 */
  text-align: center;
  padding: 60px 20px;
  font-size: 18px;
  background-color: #ffffff; /* 统一为白色背景 */
  border-radius: 16px; /* 增大了圆角 */
  border: none; /* 移除边框 */
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.04); /* 添加柔和阴影 */
}

.result-container {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
}

/* --- 职位卡片 --- */
.job-card {
  display: flex;
  background: #ffffff;
  border: none; /* 移除边框 */
  border-radius: 16px; /* 增大了圆角 */
  padding: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  align-items: center;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.04); /* 添加柔和阴影 */
}
.job-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.08); /* 增强悬浮阴影 */
}

.job-card-main {
  flex-grow: 1;
  text-align: left;
}

.job-title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.job-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}
.job-salary {
  font-size: 18px;
  font-weight: 600;
  color: #fa5252;
  white-space: nowrap;
  margin-left: 20px;
}

.job-meta {
  margin-bottom: 16px;
  color: #606266;
  font-size: 14px;
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: center;
}
.job-meta span {
  display: flex;
  align-items: center;
  gap: 6px;
}
.job-meta .el-icon {
  color: #a8abb2;
}

.job-desc-preview p {
  font-size: 14px;
  color: #555;
  line-height: 1.7;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.match-score-container {
  margin-left: 24px;
  flex-shrink: 0;
}
.percentage-value {
  display: block;
  font-size: 22px;
  font-weight: bold;
}
.percentage-label {
  display: block;
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

/* --- 弹窗样式 --- */
.job-detail h2 {
  font-size: 24px;
  margin-bottom: 16px;
}
.job-detail-meta {
  font-size: 15px;
  gap: 15px;
  margin-bottom: 20px;
}
.job-desc h3, .job-skill h3, .job-warefare h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 10px;
  border-left: 3px solid #409eff;
  padding-left: 10px;
}
.job-desc pre {
  white-space: pre-wrap;
  word-wrap: break-word;
  line-height: 1.8;
  color: #333;
  font-family: inherit;
  background-color: #f8f9fa;
  padding: 15px;
  border-radius: 10px; /* 增大了圆角 */
}
.job-skill-tag, .job-warefare-tag {
  background: #ecf5ff;
  color: #409EFF;
  padding: 5px 12px;
  margin: 0 8px 8px 0;
  font-size: 14px;
  border-radius: 8px; /* 增大了圆角 */
}
.job-warefare-tag {
  background: #fdf6ec;
  color: #e6a23c;
}
.important-dialog-content {
  font-size: 18px;
}

.analysis-section {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e9ecef;
}
.analysis-report {
  background: #f8f9fa;
  border-radius: 10px; /* 增大了圆角 */
  padding: 15px;
  margin-top: 10px;
  white-space: pre-wrap;
  font-size: 14px;
  line-height: 1.7;
  color: #333;
}

/* --- 响应式布局 --- */
@media (max-width: 992px) {
  .actions-group {
    flex-direction: column;
    align-items: stretch;
    gap: 15px;
  }
  .upload-section {
    justify-content: center;
  }
  .match-button {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .card {
    padding: 20px;
  }
  .page-title {
    font-size: 26px;
  }
  .filter-form, .filter-form .el-form {
    flex-direction: column;
    align-items: stretch;
    gap: 15px;
  }
  .job-card {
    flex-direction: column;
    align-items: flex-start;
  }
  .match-score-container {
    margin-left: 0;
    margin-top: 20px;
    align-self: center;
  }
  .job-title-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  .job-salary {
    margin-left: 0;
  }
  .upload-section {
    flex-direction: column;
    gap: 10px;
  }
}
</style>