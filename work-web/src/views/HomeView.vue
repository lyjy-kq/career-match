<template>
  <div class="home-container" :class="{ 'fade-in': isVisible }">
    <!-- 动态背景 -->
    <div class="dynamic-background">
      <div class="floating-particles">
        <div class="particle" v-for="i in 30" :key="i" :style="getParticleStyle(i)"></div>
      </div>
    </div>
    
    <!-- 主要内容 -->
    <div class="main-content">
      <!-- 头部区域 -->
      <div class="hero-section">
        <div class="hero-content">
          <div class="logo-container">
            <img src="@/assets/TrueLogo.png" alt="Logo" class="hero-logo" />
          </div>
          <h1 class="hero-title">
            <span class="gradient-text">你职我知</span>
            <span class="subtitle">智能职业匹配平台</span>
          </h1>
          <p class="hero-description">
            基于人工智能与大数据的职业推荐系统，为您的职业发展提供精准指导
          </p>
          <div class="hero-features">
            <div class="feature-item">
              <div class="feature-icon">🎯</div>
              <span>精准匹配</span>
            </div>
            <div class="feature-item">
              <div class="feature-icon">🚀</div>
              <span>快速推荐</span>
            </div>
            <div class="feature-item">
              <div class="feature-icon">💡</div>
              <span>智能分析</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 统计数据卡片 -->
      <div class="stats-section">
        <h2 class="section-title">平台数据</h2>
        <div class="stats-grid">
          <div class="stat-card" :style="{ animationDelay: '0.1s' }">
            <div class="stat-icon">📊</div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(animatedStats.pageViews) }}</div>
              <div class="stat-label">总访问量</div>
            </div>
          </div>
          
          <div class="stat-card" :style="{ animationDelay: '0.2s' }">
            <div class="stat-icon">👥</div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(animatedStats.registeredUsers) }}</div>
              <div class="stat-label">注册用户</div>
            </div>
          </div>
          
          <div class="stat-card" :style="{ animationDelay: '0.3s' }">
            <div class="stat-icon">📚</div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(animatedStats.learningSamples) }}</div>
              <div class="stat-label">学习样本</div>
            </div>
          </div>
          
          <div class="stat-card" :style="{ animationDelay: '0.4s' }">
            <div class="stat-icon">🎯</div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(animatedStats.careerRecommendations) }}</div>
              <div class="stat-label">职业推荐</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 功能介绍 -->
      <div class="features-section">
        <h2 class="section-title">核心功能</h2>
        <div class="features-grid">
          <div class="feature-card">
            <div class="feature-card-icon">🤖</div>
            <h3>AI智能匹配</h3>
            <p>使用微调后的bert模型，精准匹配简历与岗位信息</p>
          </div>
          <div class="feature-card">
            <div class="feature-card-icon">📈</div>
            <h3>数据分析</h3>
            <p>实时分析就业市场趋势，为您提供最新的行业动态和薪资信息</p>
          </div>
          <div class="feature-card">
            <div class="feature-card-icon">📝</div>
            <h3>简历优化</h3>
            <p>智能解析简历内容，提供专业的优化建议，提升求职成功率</p>
          </div>
          <div class="feature-card">
            <div class="feature-card-icon">🎓</div>
            <h3>职业规划</h3>
            <p>根据您的背景和目标，制定个性化的职业发展路径规划</p>
          </div>
        </div>
      </div>

      <!-- 底部信息 -->
      <div class="footer-section">
        <div class="footer-content">
          <p class="footer-text">
            感谢每一位用户的信任与支持，未来我们将持续优化，为更多人带来更智能的职业发展服务！
          </p>
          
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from 'vue';
import { useRoute } from 'vue-router';
import { getHomePageStatistics, incrementPageViews } from '@/api/statistics.js';
import { ElMessage } from 'element-plus';

const route = useRoute();

const stats = ref({
  pageViews: 0,
  registeredUsers: 0,
  learningSamples: 0,
  careerRecommendations: 0
});

// 每个卡片的动画数字
const animatedStats = ref({
  pageViews: 0,
  registeredUsers: 0,
  learningSamples: 0,
  careerRecommendations: 0
});

// 动画状态
const isVisible = ref(false);

// 格式化数字显示
const formatNumber = (num) => {
  if (num >= 1000000) {
    return (num / 1000000).toFixed(1) + 'M';
  } else if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'K';
  }
  return num.toString();
};

// 数字动画函数
const animateNumber = (key, end, duration = 1000) => {
  const start = 0;
  const startTime = performance.now();
  const difference = end - start;
  
  const animate = (currentTime) => {
    const elapsed = currentTime - startTime;
    const progress = Math.min(elapsed / duration, 1);
    const easeOutQuart = 1 - Math.pow(1 - progress, 4);
    const currentValue = Math.floor(start + difference * easeOutQuart);
    animatedStats.value[key] = currentValue;
    if (progress < 1) {
      requestAnimationFrame(animate);
    } else {
      animatedStats.value[key] = end;
    }
  };
  requestAnimationFrame(animate);
};

// 获取统计数据
const fetchStatistics = async () => {
  try {
    const response = await getHomePageStatistics();
    if (response.data.code === 200) {
      stats.value = response.data.data;
      // 不自动递增，等卡片动画结束后再递增
    } else {
      console.error('获取统计数据失败:', response.data.msg);
    }
  } catch (error) {
    console.error('获取统计数据异常:', error);
  }
};

// 增加访问量
const recordPageView = async () => {
  try {
    await incrementPageViews();
  } catch (error) {
    console.error('记录访问量失败:', error);
  }
};

onMounted(async () => {
  // 页面加载后触发淡入动画
  setTimeout(() => {
    isVisible.value = true;
  }, 100);
  
  // 记录页面访问
  await recordPageView();
  
  // 获取统计数据
  await fetchStatistics();

  // 等待DOM渲染后启动数字动画
  nextTick(() => {
    animateNumber('pageViews', stats.value.pageViews, 1500);
    animateNumber('registeredUsers', stats.value.registeredUsers, 1500);
    animateNumber('learningSamples', stats.value.learningSamples, 1500);
    animateNumber('careerRecommendations', stats.value.careerRecommendations, 1500);
  });
});

// 监听路由变化，当进入首页时重新触发动画
watch(() => route.path, (newPath) => {
  if (newPath === '/Home' && stats.value.pageViews > 0) {
    // 延迟一点时间再开始动画，确保页面已经渲染
    setTimeout(() => {
      // startAnimation();
    }, 100);
  }
});

// 生成粒子样式
const getParticleStyle = (index) => {
  const size = Math.random() * 4 + 1
  const x = Math.random() * 100
  const y = Math.random() * 100
  const delay = Math.random() * 5
  const duration = Math.random() * 4 + 3
  const direction = Math.random() > 0.5 ? 1 : -1
  
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${x}%`,
    top: `${y}%`,
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`,
    transform: `rotate(${Math.random() * 360}deg)`,
    '--direction': direction
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  opacity: 0;
  transform: translateY(20px);
  transition: all 0.8s ease;
}

.home-container.fade-in {
  opacity: 1;
  transform: translateY(0);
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

.logo-container {
  margin-bottom: 30px;
}

.hero-logo {
  width: 120px;
  height: auto;
  filter: drop-shadow(0 8px 16px rgba(0, 0, 0, 0.1));
  animation: logoFloat 3s ease-in-out infinite;
}

@keyframes logoFloat {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
}

.hero-title {
  margin-bottom: 20px;
}

.hero-title .gradient-text {
  display: block;
  font-size: 3.5rem;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea, #323295);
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
  margin-bottom: 40px;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
}

.hero-features {
  display: flex;
  justify-content: center;
  gap: 40px;
  flex-wrap: wrap;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 24px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.feature-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
}

.feature-icon {
  font-size: 1.5rem;
}

.feature-item span {
  font-weight: 600;
  color: #374151;
}

/* 统计数据区域 */
.stats-section {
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
  background: linear-gradient(135deg, #667eea, #323295);
  border-radius: 2px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr); /* 一行四个 */
  gap: 30px;
  margin-bottom: 40px;
}
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
@media (max-width: 700px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  opacity: 0;
  transform: translateY(30px);
  animation: cardSlideIn 0.6s ease-out forwards;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(135deg, #667eea, #323295);
}

.stat-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

@keyframes cardSlideIn {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.stat-icon {
  font-size: 2.5rem;
  margin-bottom: 20px;
}

.stat-content {
  margin-bottom: 20px;
}

.stat-value {
  font-size: 2.5rem;
  font-weight: 800;
  color: #1f2937;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 1rem;
  color: #6b7280;
  font-weight: 500;
}

/* 功能介绍区域 */
.features-section {
  margin-bottom: 80px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr); /* 一行四个 */
  gap: 30px;
}
@media (max-width: 1200px) {
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
@media (max-width: 700px) {
  .features-grid {
    grid-template-columns: 1fr;
  }
}

.feature-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 40px 30px;
  text-align: center;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.feature-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05), rgba(118, 75, 162, 0.05));
  opacity: 0;
  transition: opacity 0.3s ease;
}

.feature-card:hover::before {
  opacity: 1;
}

.feature-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

.feature-card-icon {
  font-size: 3rem;
  margin-bottom: 20px;
  display: block;
}

.feature-card h3 {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 15px;
}

.feature-card p {
  color: #6b7280;
  line-height: 1.6;
  font-size: 1rem;
}

/* 底部区域 */
.footer-section {
  text-align: center;
  padding: 60px 0;
}

.footer-content {
  max-width: 800px;
  margin: 0 auto;
}

.footer-text {
  font-size: 1.1rem;
  color: #4b5563;
  line-height: 1.8;
  margin-bottom: 40px;
}

.footer-stats {
  display: flex;
  justify-content: center;
  gap: 60px;
  flex-wrap: wrap;
}

.footer-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.footer-stat-number {
  font-size: 2rem;
  font-weight: 800;
  color: #667eea;
  margin-bottom: 8px;
}

.footer-stat-label {
  font-size: 0.9rem;
  color: #6b7280;
  font-weight: 500;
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
  
  .hero-features {
    gap: 20px;
  }
  
  .feature-item {
    padding: 12px 20px;
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
  }
  
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
  }
  
  .footer-stats {
    gap: 40px;
  }
  
  .section-title {
    font-size: 2rem;
  }
}

@media (max-width: 480px) {
  .hero-title .gradient-text {
    font-size: 2rem;
  }
  
  .hero-features {
    flex-direction: column;
    align-items: center;
  }
  
  .stat-card {
    padding: 20px;
  }
  
  .feature-card {
    padding: 30px 20px;
  }
}
</style>
