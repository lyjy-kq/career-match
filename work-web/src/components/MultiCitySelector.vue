<template>
  <div class="multi-city-selector">
    <el-form-item label="期望工作城市" prop="locations">
      <div class="city-selector-container">
        <!-- 已选择的城市标签 -->
        <div class="selected-cities" v-if="selectedCities.length > 0">
          <el-tag
            v-for="city in selectedCities"
            :key="city"
            closable
            @close="removeCity(city)"
            class="city-tag"
          >
            {{ city }}
          </el-tag>
        </div>
        
        <!-- 城市选择下拉框 -->
        <el-select
          v-model="currentCity"
          placeholder="请选择城市"
          filterable
          clearable
          @change="addCity"
          class="city-select"
        >
          <el-option
            v-for="city in availableCities"
            :key="city"
            :label="city"
            :value="city"
            :disabled="selectedCities.includes(city)"
          />
        </el-select>
        
        <!-- 快速选择按钮 -->
        <div class="quick-select" v-if="selectedCities.length === 0">
          <el-button
            v-for="group in cityGroups"
            :key="group.name"
            size="small"
            @click="selectCityGroup(group.cities)"
            class="quick-select-btn"
          >
            {{ group.name }}
          </el-button>
        </div>
      </div>
      
      <!-- 提示信息 -->
      <div class="tips">
        <el-text size="small" type="info">
          可选择多个城市，系统将为您匹配这些城市的职位
        </el-text>
      </div>
    </el-form-item>
  </div>
</template>

<script>
export default {
  name: 'MultiCitySelector',
  props: {
    modelValue: {
      type: Array,
      default: () => []
    },
    maxCities: {
      type: Number,
      default: 5
    }
  },
  emits: ['update:modelValue'],
  data() {
    return {
      currentCity: '',
      selectedCities: [],
      isInternalUpdate: false, // 添加标志位防止循环更新
      // 支持的城市列表
      availableCities: [
        '北京', '上海', '广州', '深圳', '成都', '杭州', '武汉', '重庆', '西安', '天津',
        '苏州', '南京', '长沙', '郑州', '东莞', '青岛', '沈阳', '合肥', '佛山', '福州',
        '厦门', '哈尔滨', '济南', '温州', '南宁', '长春', '石家庄', '贵阳', '南昌',
        '常州', '金华', '无锡', '惠州', '太原', '昆明', '烟台', '嘉兴', '南通', '大连',
        '泉州', '宁波', '兰州', '乌鲁木齐', '中山', '临沂', '珠海'
      ],
      // 城市分组，用于快速选择
      cityGroups: [
        {
          name: '一线城市',
          cities: ['北京', '上海', '广州', '深圳']
        },
        {
          name: '新一线城市',
          cities: ['成都', '杭州', '武汉', '重庆', '西安', '天津', '苏州', '南京', '长沙', '郑州']
        },
        {
          name: '热门城市',
          cities: ['杭州', '成都', '武汉', '西安', '苏州', '南京', '长沙', '青岛', '厦门', '无锡']
        }
      ]
    }
  },
  watch: {
    modelValue: {
      handler(newVal) {
        // 避免循环更新
        if (!this.isInternalUpdate) {
          this.selectedCities = [...newVal]
        }
      },
      immediate: true
    },
    selectedCities: {
      handler(newVal) {
        // 设置标志位，防止循环更新
        this.isInternalUpdate = true
        this.$emit('update:modelValue', newVal)
        // 使用 nextTick 确保在下一个事件循环中重置标志位
        this.$nextTick(() => {
          this.isInternalUpdate = false
        })
      },
      deep: true
    }
  },
  methods: {
    addCity(city) {
      if (city && !this.selectedCities.includes(city)) {
        if (this.selectedCities.length >= this.maxCities) {
          this.$message.warning(`最多只能选择${this.maxCities}个城市`)
          return
        }
        this.selectedCities.push(city)
        this.currentCity = ''
      }
    },
    removeCity(city) {
      const index = this.selectedCities.indexOf(city)
      if (index > -1) {
        this.selectedCities.splice(index, 1)
      }
    },
    selectCityGroup(cities) {
      const availableSlots = this.maxCities - this.selectedCities.length
      const citiesToAdd = cities.slice(0, availableSlots)
      
      citiesToAdd.forEach(city => {
        if (!this.selectedCities.includes(city)) {
          this.selectedCities.push(city)
        }
      })
      
      if (cities.length > availableSlots) {
        this.$message.warning(`已达到最大选择数量${this.maxCities}个城市`)
      }
    },
    clearAll() {
      this.selectedCities = []
    }
  }
}
</script>

<style scoped>
.multi-city-selector {
  width: 100%;
}

.city-selector-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.selected-cities {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  min-height: 32px;
  padding: 4px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background-color: #fafafa;
}

.city-tag {
  margin: 2px;
}

.city-select {
  width: 100%;
}

.quick-select {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.quick-select-btn {
  font-size: 12px;
  padding: 4px 8px;
}

.tips {
  margin-top: 8px;
}
</style> 