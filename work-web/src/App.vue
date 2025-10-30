<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue';
import { useRoute } from 'vue-router';
import { useUserStore } from '@/stores/user.js';
import EmploymentNav from '@/views/Bar/EmploymentNav.vue';
import JobDataNav from '@/views/Bar/JobDataNav.vue';
import UserNavBar from '@/components/UserNavBar.vue';
import FooterComponent from "@/views/Bar/FooterComponent.vue";
import * as THREE from 'three';
import CLOUDS from 'vanta/dist/vanta.clouds.min';

const route = useRoute(); // 获取当前路由
const userStore = useUserStore();

const vantaRef = ref(null);
let vantaEffect = null;

onMounted(() => {
  if (!vantaEffect && vantaRef.value) {
    vantaEffect = CLOUDS({
      el: vantaRef.value,
      THREE: THREE,
      mouseControls: true,
      touchControls: true,
      gyroControls: false,
      minHeight: 200.00,
      minWidth: 200.00,
      // 云朵颜色配置 - 让云朵更加明亮温暖
      //cloudColor: 0xf1efee   , // 云朵颜色设为更淡的蓝色白色
      cloudShadowColor: 0x87ceeb, // 云朵阴影颜色设为天蓝色
      skyColor: 0x87ceeb, // 天空颜色设为明亮的天蓝色
      sunGlareColor: 0xffd700, // 太阳光晕颜色设为金黄色，更加明亮
     // sunlightColor: 0xfff8dc, // 阳光颜色设为温暖的米色
      speed: 1.0, // 云朵移动速度
      texturePath: undefined, // 使用默认纹理
      // 云朵密度和大小
      cloudCount: 50, // 增加云朵数量
      cloudSize: 1.5, // 增大云朵尺寸
      // 背景颜色
      backgroundColor: 0x87ceeb // 背景设为天蓝色，让云朵更突出
    });
  }
});
onBeforeUnmount(() => {
  if (vantaEffect) {
    vantaEffect.destroy();
    vantaEffect = null;
  }
});

// 判断是否显示导航栏
const showNavBar = computed(() => {
  return route.name !== 'login' && userStore.isLoggedIn;
});

// 判断是否显示左侧导航栏（在管理员控制台页面隐藏）
const showLeftNavBar = computed(() => {
  return route.name !== 'login' && route.name !== 'admin' && route.name !== 'adminProfile';
});

// 根据当前路由判断显示哪个二级导航
const currentSecondaryNav = computed(() => {
  const path = route.path;
  
  // 就业数据相关页面
  if (
    [
      '/china', '/education', '/company', '/skill', '/ability',
      '/DetailSkill', '/DetailEdu', '/DetailExp', '/DetailCompany',
      '/salary/qualification', '/salary/experience',
      '/profession', '/trend', '/trend2'
    ].includes(path) ||
      path.startsWith('/china/') || 
    path.startsWith('/salary/')
  ) {
    return 'employment';
  }
  
  // 岗位数据相关页面
  if (['/profession', '/trend', '/trend2'].includes(path)) {
    return 'job-data';
  }
  
  // 职业匹配页面不显示二级导航
  return null;
});


</script>

<template>
  <div id="app" style="position:relative; min-height:100vh;">
    <div ref="vantaRef" id="vanta-bg" style="position:fixed; z-index:0; inset:0; width:100vw; height:100vh;"></div>
    <div style="position:relative; z-index:1; min-height:100vh; display:flex; flex-direction:column;">
      <!-- 用户导航栏 -->
      <UserNavBar v-if="showNavBar" />
      
    
      <div class="main-content">
        <!-- 左侧二级导航栏 - 根据当前路由动态显示 -->
        <EmploymentNav v-if="showLeftNavBar && currentSecondaryNav === 'employment'" />
        <JobDataNav v-if="showLeftNavBar && currentSecondaryNav === 'job-data'" />
        <div class="content">
          <router-view />
        </div>
      </div>
      <FooterComponent v-if="route.name !== 'login'" />
    </div>
  </div>
</template>

<style scoped>
#app {
  display: flex;
  flex-direction: column;
  position: relative;
}

#vanta-bg {
  position: fixed;
  z-index: 0;
  inset: 0;
  width: 100vw;
  height: 100vh;
}

.main-content {
  flex: 1; /* 使主内容区域占据剩余空间 */
  display: flex; /* Flex布局 */
  margin-top: 10px; /* 给主内容区域添加一些顶部间距 */
}

.content {
  flex: 1; /* 右侧内容区域占据剩余空间 */
}
</style>
