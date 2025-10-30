<template>
  <div class="analysis-report-view">
    <h2>分析报告</h2>
    <div v-html="htmlReport" class="ai-report-html"></div>
    <div class="button-group">
      <el-button @click="downloadMarkdown">下载为Markdown</el-button>
      <el-button @click="goBack">返回岗位匹配</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import MarkdownIt from 'markdown-it';

const route = useRoute();
const router = useRouter();
const md = new MarkdownIt();

const analysisReport = ref('');
const htmlReport = computed(() => md.render(analysisReport.value || ''));

onMounted(() => {
  // 优先从路由参数获取，否则从localStorage获取
  analysisReport.value = route.query.report || localStorage.getItem('analysisReport') || '';
});

function downloadMarkdown() {
  const blob = new Blob([analysisReport.value], { type: 'text/markdown;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = '分析报告.md';
  a.click();
  URL.revokeObjectURL(url);
}

function goBack() {
  router.push({ name: 'match' });
}
</script>

<style scoped>
.analysis-report-view {
  max-width: 800px;      /* 或 700px，根据你喜欢的宽度调整 */
  margin: 40px auto;     /* 上下40px，两侧自动居中 */
  background: #fff;
  padding: 32px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.ai-report-html {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  background: #fafbfc;
  padding: 24px;
  border-radius: 8px;
  margin-bottom: 24px;
  /* 不需要max-width，交给外层控制 */
}

.ai-report-html h1, .ai-report-html h2, .ai-report-html h3, .ai-report-html h4 {
  color: #2d8cf0;
  margin-top: 1.2em;
}
.ai-report-html ul, .ai-report-html ol {
  margin-left: 1.5em;
}
.ai-report-html strong {
  color: #d14;
}
</style> 