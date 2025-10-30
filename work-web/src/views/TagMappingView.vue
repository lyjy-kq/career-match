<template>
  <div class="tag-mapping-container">
    <h2>标签映射管理</h2>
    
    <!-- 当前映射配置 -->
    <div class="mapping-section">
      <h3>当前映射配置</h3>
      
      <div class="mapping-grid">
        <!-- 能力要求映射 -->
        <div class="mapping-card">
          <h4>能力要求映射</h4>
          <div class="mapping-list">
            <div v-for="(chineseName, tag) in skillMapping" :key="tag" class="mapping-item">
              <span class="tag">{{ tag }}</span>
              <span class="arrow">→</span>
              <span class="chinese-name">{{ chineseName }}</span>
            </div>
          </div>
        </div>
        
        <!-- 职责要求映射 -->
        <div class="mapping-card">
          <h4>职责要求映射</h4>
          <div class="mapping-list">
            <div v-for="(chineseName, tag) in divideMapping" :key="tag" class="mapping-item">
              <span class="tag">{{ tag }}</span>
              <span class="arrow">→</span>
              <span class="chinese-name">{{ chineseName }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 添加新映射 -->
    <div class="add-mapping-section">
      <h3>添加新映射</h3>
      <div class="add-form">
        <el-select v-model="newMapping.type" placeholder="选择类型" style="width: 120px; margin-right: 10px;">
          <el-option label="能力要求" value="skill"></el-option>
          <el-option label="职责要求" value="divide"></el-option>
        </el-select>
        
        <el-input 
          v-model="newMapping.tag" 
          placeholder="英文标签" 
          style="width: 150px; margin-right: 10px;">
        </el-input>
        
        <el-input 
          v-model="newMapping.chineseName" 
          placeholder="中文名称" 
          style="width: 150px; margin-right: 10px;">
        </el-input>
        
        <el-button type="primary" @click="addMapping" :loading="loading">
          添加映射
        </el-button>
      </div>
    </div>
    
    <!-- 刷新按钮 -->
    <div class="refresh-section">
      <el-button @click="loadMapping" :loading="loading">
        刷新映射配置
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { getTagMapping, addTagMapping } from '@/api/charts.js';
import { ElMessage } from 'element-plus';

const skillMapping = ref({});
const divideMapping = ref({});
const loading = ref(false);

const newMapping = ref({
  type: '',
  tag: '',
  chineseName: ''
});

// 加载映射配置
const loadMapping = async () => {
  try {
    loading.value = true;
    const result = await getTagMapping();
    if (result.code === 200) {
      skillMapping.value = result.data.skillMapping || {};
      divideMapping.value = result.data.divideMapping || {};
      ElMessage.success('映射配置加载成功');
    } else {
      ElMessage.error('加载映射配置失败: ' + result.message);
    }
  } catch (error) {
    console.error('加载映射配置失败:', error);
    ElMessage.error('加载映射配置失败: ' + error.message);
  } finally {
    loading.value = false;
  }
};

// 添加新映射
const addMapping = async () => {
  if (!newMapping.value.type || !newMapping.value.tag || !newMapping.value.chineseName) {
    ElMessage.warning('请填写完整的映射信息');
    return;
  }
  
  try {
    loading.value = true;
    const result = await addTagMapping(
      newMapping.value.type,
      newMapping.value.tag,
      newMapping.value.chineseName
    );
    
    if (result.code === 200) {
      ElMessage.success('映射添加成功');
      // 清空表单
      newMapping.value = {
        type: '',
        tag: '',
        chineseName: ''
      };
      // 重新加载映射配置
      await loadMapping();
    } else {
      ElMessage.error('添加映射失败: ' + result.message);
    }
  } catch (error) {
    console.error('添加映射失败:', error);
    ElMessage.error('添加映射失败: ' + error.message);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadMapping();
});
</script>

<style scoped>
.tag-mapping-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.mapping-section {
  margin-bottom: 30px;
}

.mapping-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-top: 15px;
}

.mapping-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.mapping-card h4 {
  margin: 0 0 15px 0;
  color: #333;
  border-bottom: 2px solid #409eff;
  padding-bottom: 8px;
}

.mapping-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.mapping-item {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 14px;
}

.tag {
  background: #409eff;
  color: white;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
}

.arrow {
  margin: 0 10px;
  color: #666;
  font-weight: bold;
}

.chinese-name {
  color: #333;
  font-weight: 500;
}

.add-mapping-section {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.add-mapping-section h3 {
  margin: 0 0 15px 0;
  color: #333;
}

.add-form {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.refresh-section {
  text-align: center;
}

@media (max-width: 768px) {
  .mapping-grid {
    grid-template-columns: 1fr;
  }
  
  .add-form {
    flex-direction: column;
    align-items: stretch;
  }
  
  .add-form .el-select,
  .add-form .el-input {
    width: 100% !important;
    margin-right: 0 !important;
  }
}
</style> 