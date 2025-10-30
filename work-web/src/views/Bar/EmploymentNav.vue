<template>
  <div class="nav-container">
    <header class="nav-header">
      <div class="nav-items">
        <div
            v-for="(item, index) in sections"
            :key="index"
            :class="['nav-item', { 'active': isActive(item.path) }]"
            @click="toggleActive(index)"
        >
          <h3 :class="{ 'active-title': isActive(item.path) }">{{ item.title }}</h3>
          <p v-if="isActive(item.path)">{{ item.description }}</p>
        </div>
      </div>
    </header>
  </div>
</template>

<script>
export default {
  data() {
    return {
      sections: [
        {title: '省份相关数据', description: '了解各省份的相关数据及趋势分析', path: '/china'},
        {title: '薪资与学历/经验关系', description: '探讨薪资水平与学历/经验之间的关系', path: '/education'},
    
        {title: '职业要求技能', description: '分析对应职业所需技能', path: '/skill'},
        {title: '专业分析', description: '当下主流公司的专业需求分析', path: '/profession'},
       
      ]
    };
  },
  methods: {
    toggleActive(index) {
      const item = this.sections[index];
      this.$router.push(item.path);
    },
    isActive(path) {
      const currentPath = this.$route.path;
      if (path === '/china') {
        return currentPath === '/china' || currentPath.startsWith('/china/');
      }
      if (path === '/education') {
        return currentPath === '/education' || currentPath.startsWith('/salary/') || currentPath === '/DetailEdu' || currentPath === '/DetailExp';
      }
      if (path === '/company') {
        return currentPath === '/company' || currentPath === '/DetailCompany';
      }
      if (path === '/skill') {
        return currentPath === '/skill' || currentPath === '/ability' || currentPath === '/DetailSkill';
      }
      return currentPath === path;
    }
  }
};
</script>

<style>
.nav-container {
  display: flex;
}

.nav-header {
  display: flex;
}

.nav-items {
  display: flex;
  flex-direction: column;
  position: relative;
  font-size: 1.1em;
  width: 180px;
}

.nav-item {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  width: 100%;
  padding: 16px;
  margin: -5px 0;
  border-radius: 8px;
  color: #666;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  height: 65px;
  border: 1px solid #e0e0e0;
}

.nav-item:hover {
  background-color: #f8f8f8; /* 悬停时浅灰色背景 */
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.nav-item.active {
  background-color: #f0f0f0;
  color: #333;
  transform: scale(1.05);
  z-index: 1;
  height: 90px;
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.2);
  border-color: #d0d0d0;
}

.nav-item h3 {
  font-size: 0.9em;
  margin: 0;
}

.active-title {
  font-size: 1.1em;
  margin: 5px;
}

.nav-description {
  margin-left: 20px; /* 描述区域与卡片的间距 */
}

.footer {
  text-align: center;
  margin-top: 20px;
  padding: 10px;
  background-color: #f0f0f0;
}

.nav-item p {
  text-align: center;
  margin: 5px 0; /* 将上下的 margin 设置为更小的值 */
  color: inherit; /* 继承父元素的颜色 */
}
</style> 