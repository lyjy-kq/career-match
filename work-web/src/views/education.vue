<script setup>
import { onMounted, ref, nextTick, onBeforeUnmount } from 'vue';
import * as echarts from 'echarts';
import { getSalaryByEducationService, getSalaryByExperienceService } from '@/api/charts.js';
import { useRouter } from 'vue-router';
import { Promotion, Switch } from "@element-plus/icons-vue";

const router = useRouter();
const currentChart = ref(1); // 当前显示的图表（1：学历薪资关系，2：工作经验）

const myChart = ref(null); // 当前图表实例
const errorMsg = ref(null);
const where =ref("与工作经验关系")
const chartContainerHeight = ref(window.innerHeight * 0.7); // 动态设置高度

function resizeChart() {
  chartContainerHeight.value = window.innerHeight * 0.7;
  if (myChart.value) myChart.value.resize(); // 图表大小调整
}

// 切换图表
function showChart(chartNumber) {
  currentChart.value = chartNumber;
  if (chartNumber === 1) {
    getDataForSalaryByEducation();
    where.value="与工作经验关系";
  } else if (chartNumber === 2) {
    getDataForSalaryByExperience();
    where.value="与学历关系";
  }
}

// 获取并初始化薪资与学历关系图
async function getDataForSalaryByEducation() {
  try {
    const result = await getSalaryByEducationService();
    if (!result || !result.data || result.data.code !== 200) {
      throw new Error('API 返回的数据为空或者格式不正确');
    }

    const data = result.data.data;
    const xAxisData = data.map(item => item.degree);
    const avgLeastSalaryData = data.map(item => (item.avg_least_salary / 1000).toFixed(1));
    const avgHighestSalaryData = data.map(item => (item.avg_highest_salary / 1000).toFixed(1));

    initSalaryChart('不同学历的平均薪资范围 (K/月)', xAxisData, avgLeastSalaryData, avgHighestSalaryData);
  } catch (error) {
    errorMsg.value = '获取数据时出错: ' + error.message;
    console.error('Error fetching data:', error);
  }
}

// 获取并初始化薪资与经验关系图
async function getDataForSalaryByExperience() {
  try {
    const result = await getSalaryByExperienceService();
    if (!result || !result.data || result.data.code !== 200) {
      throw new Error('API 返回的数据为空或者格式不正确');
    }

    const data = result.data.data;
    const xAxisData = data.map(item => item.experience + '年');
    const avgLeastSalaryData = data.map(item => (item.avg_least_salary / 1000).toFixed(1));
    const avgHighestSalaryData = data.map(item => (item.avg_highest_salary / 1000).toFixed(1));

    initSalaryChart('不同工作经验的平均薪资范围 (K/月)', xAxisData, avgLeastSalaryData, avgHighestSalaryData);
  } catch (error) {
    errorMsg.value = '获取数据时出错: ' + error.message;
    console.error('Error fetching data:', error);
  }
}


// 初始化薪资图表 (通用)
function initSalaryChart(title, xAxisData, seriesData1, seriesData2) {
  const chartDom = document.getElementById('chart-container');
  if (!chartDom) {
    console.error('Chart container DOM element not found');
    return;
  }

  if (myChart.value) {
    myChart.value.dispose();
  }
  
  chartDom.style.width = '100%';
  chartDom.style.height = '80%';
  myChart.value = echarts.init(chartDom);

  const option = {
    title: {
      text: title,
      left: 'center',
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['平均最低薪资', '平均最高薪资'],
      top: 'bottom'
    },
    xAxis: {
      type: 'category',
      data: xAxisData,
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '{value} K'
      }
    },
    series: [
      {
        name: '平均最低薪资',
        type: 'bar',
        data: seriesData1,
        itemStyle: { color: '#5470C6' }
      },
      {
        name: '平均最高薪资',
        type: 'bar',
        data: seriesData2,
        itemStyle: { color: '#91CC75' }
      }
    ],
  };

  myChart.value.setOption(option);
}

onMounted(async () => {
  await nextTick();
  showChart(1);
  window.addEventListener('resize', resizeChart);
});

onBeforeUnmount(() => {
  if (myChart.value) myChart.value.dispose();
  window.removeEventListener('resize', resizeChart);
});

// 切换按钮的功能
function switchC() {
  if (currentChart.value === 1) {
    showChart(2); // 切换到工作经验图表
  } else {
    showChart(1); // 切换到学历要求图表
  }
}
</script>

<template>
  <div class="about">
    <div class="chart-container">
      <el-icon></el-icon>
      <div @click="switchC" class="toggle-button" style="display: flex; align-items: center;">
        <Switch style="width: 1.5em; height: 1.5em; margin-right: 8px"></Switch>
        <span>切换到{{where}}</span>

      </div>

      <div id="chart-container" class="echarts-container"></div>
    </div>
    <p v-if="errorMsg">{{ errorMsg }}</p>
  </div>
</template>

<style scoped>
.about {
  min-height: 100vh;
  display: flex;
  flex-direction: column; /* 列布局 */
  align-items: center; /* 水平居中 */
  background-color: transparent; /* 背景色 */
  padding: 20px; /* 内边距 */
}

.chart-container {
  position: relative;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  width: 72%;
  height: 760px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
  margin: 20px 0;
}

.toggle-button {
  position: absolute;
  top: 20px;
  right: 20px;
  padding: 10px 20px;
  font-size: 16px;
  cursor: pointer;
  background-color: #fff; /* 白色背景 */
  color: #666; /* 浅灰色文字 */
  border: 1px solid #e0e0e0; /* 浅灰色边框 */
  border-radius: 5px;
  transition: all 0.3s ease;
  z-index: 1;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.toggle-button:hover {
  background-color: #f8f8f8; /* 悬停时浅灰色背景 */
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.toggle-button:active {
  background-color: #f0f0f0; /* 点击时浅灰色背景 */
  color: #333; /* 点击时深灰色文字 */
}

.echarts-container {
  width: 100%;
  height: 100%;
  margin-top: 3%;
}

</style>
