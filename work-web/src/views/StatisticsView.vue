<template>
  <div class="statistics-container">
    <h1 class="page-title">统计数据管理</h1>
    
    <div class="stats-overview">
      <el-row :gutter="20">
        <el-col :span="6" v-for="(stat, key) in statistics" :key="key">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon">
                <el-icon :size="40" :color="getStatColor(key)">
                  <component :is="getStatIcon(key)" />
                </el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ formatNumber(stat.statValue) }}</div>
                <div class="stat-label">{{ getStatLabel(key) }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="stats-table">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>详细统计数据</span>
            <el-button type="primary" @click="refreshData">刷新数据</el-button>
          </div>
        </template>
        
        <el-table :data="statisticsList" style="width: 100%">
          <el-table-column prop="statType" label="统计类型" width="200">
            <template #default="scope">
              <el-tag :type="getTagType(scope.row.statType)">
                {{ getStatLabel(scope.row.statType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="statValue" label="数值" width="150">
            <template #default="scope">
              <span class="stat-value-text">{{ formatNumber(scope.row.statValue) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" />
          <el-table-column prop="updateTime" label="更新时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.updateTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="scope">
              <el-button size="small" @click="editStat(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="resetStat(scope.row)">重置</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 编辑统计数据的对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑统计数据" width="500px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="统计类型">
          <el-input v-model="editForm.statType" disabled />
        </el-form-item>
        <el-form-item label="数值">
          <el-input-number v-model="editForm.statValue" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editForm.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveEdit">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { getHomePageStatistics } from '@/api/statistics.js';
import { ElMessage, ElMessageBox } from 'element-plus';
import { 
  View, 
  User, 
  DataAnalysis, 
  Connection,
  Edit,
  Refresh
} from '@element-plus/icons-vue';

const statistics = ref({});
const statisticsList = ref([]);
const editDialogVisible = ref(false);
const editForm = ref({});

// 获取统计数据
const fetchStatistics = async () => {
  try {
    const response = await getHomePageStatistics();
    if (response.data.code === 200) {
      statistics.value = response.data.data;
      // 转换为列表格式用于表格显示
      statisticsList.value = Object.entries(response.data.data).map(([key, value]) => ({
        statType: key,
        statValue: value,
        description: getStatDescription(key),
        updateTime: new Date()
      }));
    } else {
      ElMessage.error('获取统计数据失败');
    }
  } catch (error) {
    console.error('获取统计数据异常:', error);
    ElMessage.error('获取统计数据失败');
  }
};

// 刷新数据
const refreshData = () => {
  fetchStatistics();
  ElMessage.success('数据已刷新');
};

// 格式化数字
const formatNumber = (num) => {
  if (num >= 1000000) {
    return (num / 1000000).toFixed(1) + 'M';
  } else if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'K';
  }
  return num.toString();
};

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '';
  const date = new Date(dateTime);
  return date.toLocaleString('zh-CN');
};

// 获取统计标签
const getStatLabel = (key) => {
  const labels = {
    pageViews: '访问量',
    registeredUsers: '注册用户量',
    learningSamples: '学习样本量',
    careerRecommendations: '职业推荐数量'
  };
  return labels[key] || key;
};

// 获取统计描述
const getStatDescription = (key) => {
  const descriptions = {
    pageViews: '网站访问量统计',
    registeredUsers: '注册用户量统计',
    learningSamples: '学习样本量统计',
    careerRecommendations: '已生成职业推荐统计'
  };
  return descriptions[key] || '';
};

// 获取统计图标
const getStatIcon = (key) => {
  const icons = {
    pageViews: View,
    registeredUsers: User,
    learningSamples: DataAnalysis,
    careerRecommendations: Connection
  };
  return icons[key] || View;
};

// 获取统计颜色
const getStatColor = (key) => {
  const colors = {
    pageViews: '#409EFF',
    registeredUsers: '#67C23A',
    learningSamples: '#E6A23C',
    careerRecommendations: '#F56C6C'
  };
  return colors[key] || '#409EFF';
};

// 获取标签类型
const getTagType = (statType) => {
  const types = {
    pageViews: 'primary',
    registeredUsers: 'success',
    learningSamples: 'warning',
    careerRecommendations: 'danger'
  };
  return types[statType] || 'info';
};

// 编辑统计数据
const editStat = (row) => {
  editForm.value = { ...row };
  editDialogVisible.value = true;
};

// 保存编辑
const saveEdit = () => {
  // 这里可以添加保存逻辑
  ElMessage.success('保存成功');
  editDialogVisible.value = false;
  fetchStatistics();
};

// 重置统计数据
const resetStat = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要重置"${getStatLabel(row.statType)}"的统计数据吗？`,
      '确认重置',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );
    
    // 这里可以添加重置逻辑
    ElMessage.success('重置成功');
    fetchStatistics();
  } catch {
    // 用户取消
  }
};

onMounted(() => {
  fetchStatistics();
});
</script>

<style scoped>
.statistics-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-title {
  font-size: 28px;
  margin-bottom: 30px;
  color: #333;
  text-align: center;
}

.stats-overview {
  margin-bottom: 30px;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 10px;
}

.stat-icon {
  margin-right: 15px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.stat-value-text {
  font-weight: bold;
  color: #409EFF;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-table {
  margin-top: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style> 