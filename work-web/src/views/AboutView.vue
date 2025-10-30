<template>
  <div class="about-container">
    <!-- 动态背景 -->
    <div class="dynamic-background">
      <div class="floating-particles">
        <div class="particle" v-for="i in 20" :key="i" :style="getParticleStyle(i)"></div>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="main-content">
      <!-- 头部区域 -->
      <div class="hero-section">
        <div class="hero-content">
          <h1 class="hero-title">
            <span class="gradient-text">需求工程师</span>
            <span class="subtitle">岗位分析报告</span>
          </h1>
          <p class="hero-description">
            基于真实招聘数据的深度分析，为您揭示需求工程师岗位的学历和经验要求分布
          </p>
        </div>
      </div>

      <!-- 图表区域 -->
      <div class="charts-section">
        <div class="charts-grid">
          <div class="chart-card">
            <div class="chart-header">
              <div class="chart-icon">🎓</div>
              <h3>学历要求分布</h3>
              <p>需求工程师岗位对学历的要求情况</p>
            </div>
            <div class="chart-container">
              <div id="main1" class="chart-content"></div>
            </div>
          </div>
          
          <div class="chart-card">
            <div class="chart-header">
              <div class="chart-icon">💼</div>
              <h3>经验要求分布</h3>
              <p>需求工程师岗位对工作经验的要求情况</p>
            </div>
            <div class="chart-container">
              <div id="main2" class="chart-content"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- 分析结论 -->
      <div class="analysis-section">
        <h2 class="section-title">分析结论</h2>
        <div class="conclusions-grid">
          <div class="conclusion-card">
            <div class="conclusion-icon">📊</div>
            <h4>学历要求</h4>
            <p>本科及以上学历是主流要求，占比超过80%，硕士学历也有一定需求</p>
          </div>
          <div class="conclusion-card">
            <div class="conclusion-icon">⏰</div>
            <h4>经验要求</h4>
            <p>3-5年工作经验是最受欢迎的范围，其次是1-3年，适合不同阶段的求职者</p>
          </div>
          <div class="conclusion-card">
            <div class="conclusion-icon">🎯</div>
            <h4>求职建议</h4>
            <p>建议具备本科以上学历，积累3-5年相关工作经验，提升竞争力</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import * as echarts from 'echarts';

// 使用 ref 来创建两个响应式的 ECharts 实例
const myChart1 = ref(null);
const myChart2 = ref(null);

// 生成粒子样式
const getParticleStyle = (index) => {
  const size = Math.random() * 3 + 1;
  const x = Math.random() * 100;
  const y = Math.random() * 100;
  const delay = Math.random() * 5;
  const duration = Math.random() * 4 + 3;
  const direction = Math.random() > 0.5 ? 1 : -1;
  
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${x}%`,
    top: `${y}%`,
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`,
    transform: `rotate(${Math.random() * 360}deg)`,
    '--direction': direction
  };
};

// 初始化两个 ECharts 实例的函数
function initChart1(chartDom, chartRef) {
  if (chartDom) {
    chartRef.value = echarts.init(chartDom);
    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        },
        backgroundColor: 'rgba(255, 255, 255, 0.95)',
        borderColor: '#667eea',
        textStyle: {
          color: '#333'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: [
        {
          type: 'category',
          data: ['中专', '高中', '大专', '本科', '硕士', '博士', '不限'],
          axisTick: {
            alignWithLabel: true
          },
          axisLabel: {
            color: '#666',
            fontSize: 12
          },
          axisLine: {
            lineStyle: {
              color: '#ddd'
            }
          }
        }
      ],
      yAxis: [
        {
          type: 'value',
          axisLabel: {
            color: '#666',
            fontSize: 12
          },
          axisLine: {
            lineStyle: {
              color: '#ddd'
            }
          },
          splitLine: {
            lineStyle: {
              color: '#f0f0f0'
            }
          }
        }
      ],
      series: [
        {
          name: '岗位数量',
          type: 'bar',
          barWidth: '60%',
          data: [14, 7, 1409, 6284, 333, 6, 136],
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#667eea' },
              { offset: 1, color: '#764ba2' }
            ]),
            borderRadius: [4, 4, 0, 0]
          },
          label: {
            show: true,
            position: 'top',
            valueAnimation: true,
            formatter: '{c}',
            color: '#333',
            fontSize: 12
          }
        }
      ]
    };
    chartRef.value.setOption(option);
  }
}

function initChart2(chartDom, chartRef) {
  if (chartDom) {
    chartRef.value = echarts.init(chartDom);
    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        },
        backgroundColor: 'rgba(255, 255, 255, 0.95)',
        borderColor: '#f093fb',
        textStyle: {
          color: '#333'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: [
        {
          type: 'category',
          data: ['经验不限', '1年以内', '1-3年', '3-5年', '5-10年', '10年以上'],
          axisTick: {
            alignWithLabel: true
          },
          axisLabel: {
            color: '#666',
            fontSize: 12
          },
          axisLine: {
            lineStyle: {
              color: '#ddd'
            }
          }
        }
      ],
      yAxis: [
        {
          type: 'value',
          axisLabel: {
            color: '#666',
            fontSize: 12
          },
          axisLine: {
            lineStyle: {
              color: '#ddd'
            }
          },
          splitLine: {
            lineStyle: {
              color: '#f0f0f0'
            }
          }
        }
      ],
      series: [
        {
          name: '岗位数量',
          type: 'bar',
          barWidth: '60%',
          data: [823, 40, 1838, 3591, 1822, 75],
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#f093fb' },
              { offset: 1, color: '#f5576c' }
            ]),
            borderRadius: [4, 4, 0, 0]
          },
          label: {
            show: true,
            position: 'top',
            valueAnimation: true,
            formatter: '{c}',
            color: '#333',
            fontSize: 12
          }
        }
      ]
    };
    chartRef.value.setOption(option);
  }
}

// 在组件挂载后初始化两个 ECharts 实例
onMounted(() => {
  // 延迟初始化，确保DOM已经渲染
  setTimeout(() => {
    initChart1(document.getElementById('main1'), myChart1);
    initChart2(document.getElementById('main2'), myChart2);
  }, 100);
});
</script>

<style scoped>
.about-container {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

/* 动态背景 */
.dynamic-background {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  overflow: hidden;
}



.floating-particles {
  position: absolute;
  width: 100%;
  height: 100%;
}

.particle {
  position: absolute;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 50%;
  animation: float var(--animation-duration, 6s) ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) translateX(0px) rotate(0deg);
    opacity: 0.6;
  }
  25% {
    transform: translateY(-20px) translateX(calc(15px * var(--direction, 1))) rotate(90deg);
    opacity: 0.8;
  }
  50% {
    transform: translateY(-35px) translateX(calc(25px * var(--direction, 1))) rotate(180deg);
    opacity: 1;
  }
  75% {
    transform: translateY(-20px) translateX(calc(15px * var(--direction, 1))) rotate(270deg);
    opacity: 0.8;
  }
}

/* 主要内容 */
.main-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

/* 头部区域 */
.hero-section {
  text-align: center;
  margin-bottom: 80px;
  padding: 60px 0;
}

.hero-content {
  max-width: 800px;
  margin: 0 auto;
}

.hero-title {
  margin-bottom: 20px;
}

.hero-title .gradient-text {
  display: block;
  font-size: 3.5rem;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea, #764ba2);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 10px;
}

.hero-title .subtitle {
  display: block;
  font-size: 1.5rem;
  color: #6b7280;
  font-weight: 400;
}

.hero-description {
  font-size: 1.2rem;
  color: #4b5563;
  line-height: 1.8;
  max-width: 600px;
  margin: 0 auto;
}

/* 图表区域 */
.charts-section {
  margin-bottom: 80px;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 40px;
}

.chart-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.chart-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

.chart-header {
  text-align: center;
  margin-bottom: 30px;
}

.chart-icon {
  font-size: 3rem;
  margin-bottom: 15px;
}

.chart-header h3 {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 8px;
}

.chart-header p {
  color: #6b7280;
  font-size: 1rem;
}

.chart-container {
  position: relative;
  height: 400px;
  border-radius: 12px;
  overflow: hidden;
}

.chart-content {
  width: 100%;
  height: 100%;
}

/* 分析结论 */
.analysis-section {
  margin-bottom: 80px;
}

.section-title {
  text-align: center;
  font-size: 2.5rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 50px;
  position: relative;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 4px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 2px;
}

.conclusions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px;
}

.conclusion-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  padding: 30px;
  text-align: center;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.conclusion-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

.conclusion-icon {
  font-size: 2.5rem;
  margin-bottom: 20px;
}

.conclusion-card h4 {
  font-size: 1.3rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 15px;
}

.conclusion-card p {
  color: #6b7280;
  line-height: 1.6;
  font-size: 1rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-content {
    padding: 20px;
  }
  
  .hero-title .gradient-text {
    font-size: 2.5rem;
  }
  
  .hero-title .subtitle {
    font-size: 1.2rem;
  }
  
  .hero-description {
    font-size: 1rem;
  }
  
  .charts-grid {
    grid-template-columns: 1fr;
    gap: 30px;
  }
  
  .chart-card {
    padding: 20px;
  }
  
  .chart-container {
    height: 300px;
  }
  
  .conclusions-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .section-title {
    font-size: 2rem;
  }
}

@media (max-width: 480px) {
  .hero-title .gradient-text {
    font-size: 2rem;
  }
  
  .chart-card {
    padding: 15px;
  }
  
  .chart-container {
    height: 250px;
  }
  
  .conclusion-card {
    padding: 20px;
  }
}
</style>