<template>
  <div class="employment-container" :class="{ 'fade-in': isVisible }">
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
          <h1 class="hero-title">
            <span class="gradient-text">就业数据分析</span>
          </h1>
          <p class="hero-description">
            深入了解就业市场的各项数据指标，为您的职业规划提供数据支撑
          </p>
          <div class="hero-stats">
            <div class="stat-item">
              <span class="stat-number">4</span>
              <span class="stat-label">分析维度</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">定期</span>
              <span class="stat-label">数据更新</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">精准</span>
              <span class="stat-label">分析结果</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 数据卡片网格 -->
      <div class="data-grid">
        <div class="data-card" @click="navigateTo('/china')" :style="{ animationDelay: '0.1s' }">
          <div class="card-header">
            <div class="card-icon">📊</div>
            <div class="card-badge">热门</div>
          </div>
          <div class="card-content">
            <h3>省份相关数据</h3>
            <p>了解各省份的就业数据及趋势分析，掌握地域就业特点</p>
          </div>
          <div class="card-footer">
            <span class="card-action">查看详情 →</span>
          </div>
        </div>
        
        <div class="data-card" @click="navigateTo('/education')" :style="{ animationDelay: '0.2s' }">
          <div class="card-header">
            <div class="card-icon">💰</div>
            <div class="card-badge">核心</div>
          </div>
          <div class="card-content">
            <h3>薪资与学历/经验关系</h3>
            <p>探讨薪资水平与学历、工作经验之间的关联性</p>
          </div>
          <div class="card-footer">
            <span class="card-action">查看详情 →</span>
          </div>
        </div>
        
        
        
        <div class="data-card" @click="navigateTo('/skill')" :style="{ animationDelay: '0.4s' }">
          <div class="card-header">
            <div class="card-icon">🎯</div>
            <div class="card-badge">技能</div>
          </div>
          <div class="card-content">
            <h3>职业要求技能</h3>
            <p>分析对应职业所需的核心技能，提升竞争力</p>
          </div>
          <div class="card-footer">
            <span class="card-action">查看详情 →</span>
          </div>
        </div>
        
        <div class="data-card" @click="navigateTo('/profession')" :style="{ animationDelay: '0.5s' }">
          <div class="card-header">
            <div class="card-icon">🎓</div>
            <div class="card-badge">专业</div>
          </div>
          <div class="card-content">
            <h3>专业分析</h3>
            <p>当下主流公司的专业需求分析，指导专业选择</p>
          </div>
          <div class="card-footer">
            <span class="card-action">查看详情 →</span>
          </div>
        </div>
      </div>

      <!-- 底部信息 -->
      <div class="footer-section">
        <div class="footer-content">
          <p class="footer-text">
            数据来源于真实招聘信息，定期更新，为您提供最准确的就业市场洞察
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const isVisible = ref(false)

const navigateTo = (path) => {
  router.push(path)
}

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

onMounted(() => {
  // 页面加载后触发淡入动画
  setTimeout(() => {
    isVisible.value = true
  }, 100)
})
</script>

<style scoped>
.employment-container {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  opacity: 0;
  transform: translateY(20px);
  transition: all 0.8s ease;
}

.employment-container.fade-in {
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
  margin-bottom: 20px;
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

.hero-stats {
  display: flex;
  justify-content: center;
  gap: 60px;
  flex-wrap: wrap;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.stat-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
}

.stat-number {
  font-size: 2rem;
  font-weight: 800;
  color: #667eea;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 0.9rem;
  color: #6b7280;
  font-weight: 500;
}

/* 数据卡片网格 */
.data-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
  margin-bottom: 80px;
}

.data-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  cursor: pointer;
  opacity: 0;
  transform: translateY(30px);
  animation: cardSlideIn 0.6s ease-out forwards;
}

.data-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.data-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

@keyframes cardSlideIn {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-icon {
  font-size: 2.5rem;
}

.card-badge {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
}

.card-content {
  margin-bottom: 20px;
}

.card-content h3 {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 12px;
}

.card-content p {
  color: #6b7280;
  line-height: 1.6;
  font-size: 1rem;
}

.card-footer {
  border-top: 1px solid rgba(0, 0, 0, 0.1);
  padding-top: 15px;
}

.card-action {
  color: #667eea;
  font-weight: 600;
  font-size: 0.9rem;
  transition: all 0.3s ease;
}

.data-card:hover .card-action {
  color: #5a6fd8;
  transform: translateX(5px);
}

/* 底部区域 */
.footer-section {
  text-align: center;
  padding: 60px 0;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.footer-content {
  max-width: 800px;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.footer-text {
  font-size: 1.1rem;
  color: #4b5563;
  line-height: 1.8;
  margin: 0;
}



/* 响应式设计 */
@media (max-width: 768px) {
  .main-content {
    padding: 20px;
  }
  
  .hero-title .gradient-text {
    font-size: 2.5rem;
  }
  
  .hero-description {
    font-size: 1rem;
  }
  
  .hero-stats {
    gap: 30px;
  }
  
  .stat-item {
    padding: 15px;
  }
  
  .data-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .data-card {
    padding: 25px;
  }
}

@media (max-width: 480px) {
  .hero-title .gradient-text {
    font-size: 2rem;
  }
  
  .hero-stats {
    flex-direction: column;
    align-items: center;
    gap: 20px;
  }
  
  .data-card {
    padding: 20px;
  }
}
</style> 