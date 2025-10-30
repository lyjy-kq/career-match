<script setup>
import { onMounted, ref, nextTick, onBeforeUnmount } from 'vue';
import * as echarts from 'echarts';
import { getDrawDivideData } from '@/api/charts.js';
import { useRouter } from 'vue-router';
import { Switch } from "@element-plus/icons-vue";

const router = useRouter();
const pieChart2 = ref(null);
const errorMsg = ref(null);
const currentChart = ref(2);
// 动态设置高度
const chartContainerHeight = ref(window.innerHeight * 0.7); // 视口高度的70%

function resizeCharts() {
  chartContainerHeight.value = window.innerHeight * 0.7;
  if (pieChart2.value) pieChart2.value.resize();
}
function switchC() {
  if (currentChart.value === 2) {
    router.push('/ability'); // 路由跳转
  } else {
    router.push('/skill'); // 路由跳转
  }
}
// 获取饼状图数据 2 (应聘者职责的要求占比)
async function getPieData2() {
  try {
    const result = await getDrawDivideData();

    if (!result || !result.data) {
      throw new Error('API 返回的数据为空或者格式不正确');
    }

    const data = result.data;
    console.log(data);

    // 将后端返回的数据转换为饼图所需的格式
    const pieData = data.map(item => ({
      value: Number(item.value || 0),
      name: item.name || '未知'
    }));

    // 渲染饼图
    initPieChart(document.getElementById('pie2'), pieChart2, pieData);
  } catch (error) {
    errorMsg.value = '获取数据时出错: ' + error.message;
    console.error('Error fetching data:', error);
  }
}


// 初始化饼状图
function initPieChart(chartDom, chartRef, pieData) {
  if (chartDom) {
    chartRef.value = echarts.init(chartDom);
    const option = {
      title:{
        text:"职责要求一览",
        left: "center",
        top: 40,
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)',
      },
      series: [
        {
          name: '数据',
          type: 'pie',
          radius: '50%',
          data: pieData,
          label: {
            show: true,
            position: 'outside', // Displays the label outside the pie chart slice
            formatter: '{b}: {d}%', // Shows the name and the percentage
          },
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)',
            },
          },
        },
      ],
    };
    chartRef.value.setOption(option);

  }
}

// 在组件挂载时获取数据和设置事件监听器
onMounted(async () => {
  await nextTick(); // 等待 DOM 完全挂载
  await getPieData2(); // 等待数据获取完成

  // 添加窗口大小调整监听器
  window.addEventListener('resize', resizeCharts);
});

// 在组件卸载前移除事件监听器
onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts);
});
</script>

<template>
  <div class="about">
    <!-- 饼状图 -->
    <div class="chart-container">
      <div class="switch-btn-container">
      <div @click="switchC" class="toggle-button" style="display: flex; align-items: center;">
        <Switch style="width: 1.5em; height: 1.5em; margin-right: 8px"></Switch>
        <span>切换到能力要求表</span>
        </div>
      </div>
      <div id="pie2" class="echarts-container" :style="{ height: chartContainerHeight + 'px' }"></div>
    </div>

    <!-- 错误信息展示 -->
    <p v-if="errorMsg">{{ errorMsg }}</p>
  </div>
</template>

<style scoped>
/* 设置滚动容器 */
.about {
  min-height: 100vh;
  display: flex;
  flex-direction: column; /* 列布局 */
  align-items: center; /* 水平居中 */
  background-color: transparent; /* 背景色 */
  padding: 20px; /* 内边距 */
}

.switch-btn-container {
  position: absolute;
  top: 40px;
  right: 40px;
  z-index: 2;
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
  margin: 180px auto 20px auto; /* 距离顶部更远 */
}

.section-title {
  font-size: 24px; /* 标题字体大小 */
  margin: 20px 0; /* 标题上下间距 */
  color: #333; /* 标题颜色 */
  text-align: center; /* 标题居中 */
}

.toggle-button {
  padding: 10px 20px;
  font-size: 16px;
  cursor: pointer;
  background-color: #fff; /* 白色背景 */
  color: #666; /* 浅灰色文字 */
  border: 1px solid #e0e0e0; /* 浅灰色边框 */
  border-radius: 5px; /* 圆角 */
  transition: all 0.3s ease; /* 过渡效果 */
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
  width: 100%; /* 充满父容器宽度 */
  height: 100%; /* 充满父容器高度 */
  margin-top: 3%;
}

.summary {
  margin-top: 20px; /* 与图表的间距 */
  font-size: 18px; /* 摘要字体大小 */
  color: #444; /* 摘要颜色 */
  text-align: center; /* 摘要居中 */
  max-width: 800px; /* 最大宽度 */
}
</style>
