<template>
  <div class="select-location-page">
    <van-nav-bar title="选择地址" :left-arrow="true" @click-left="goBack" />
    
    <van-search 
      v-model="searchKeyword" 
      placeholder="搜索学校/城市" 
      @search="handleSearch"
    />
    
    <div class="location-content">
      <div class="section" v-if="cities.length > 0">
        <div class="section-title">选择城市</div>
        <div class="city-list">
          <div 
            v-for="city in cities" 
            :key="city"
            class="city-item"
            :class="{ active: selectedCity === city }"
            @click="selectCity(city)"
          >
            {{ city }}
          </div>
        </div>
      </div>
      
      <div class="section" v-if="colleges.length > 0">
        <div class="section-title">选择学校</div>
        <div class="college-list">
          <div 
            v-for="college in colleges" 
            :key="college"
            class="college-item"
            :class="{ active: selectedCollege === college }"
            @click="selectCollege(college)"
          >
            {{ college }}
          </div>
        </div>
      </div>
      
      <div class="section" v-if="buildings.length > 0">
        <div class="section-title">选择楼栋</div>
        <div class="building-list">
          <div 
            v-for="building in buildings" 
            :key="building.building"
            class="building-item"
            :class="{ active: selectedBuilding === building.building, disabled: !building.state }"
            @click="selectBuilding(building)"
          >
            <span class="building-name">{{ building.building }}</span>
            <span class="building-status" :class="building.state ? 'open' : 'closed'">
              {{ building.state ? '营业中' : '休息中' }}
            </span>
          </div>
        </div>
      </div>
      
      <van-empty 
        v-if="cities.length === 0 && !loading" 
        description="暂无地址数据" 
      />
    </div>
    
    <van-loading v-if="loading" type="spinner" size="24px" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { publicApi, areasRepository } from '../api'
import { showToast } from 'vant'

const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')
const loading = ref(false)
const cities = ref([])
const colleges = ref([])
const buildings = ref([])
const selectedCity = ref('')
const selectedCollege = ref('')
const selectedBuilding = ref('')

const goBack = () => {
  router.back()
}

const loadCities = async () => {
  loading.value = true
  try {
    const result = await publicApi.getCities()
    cities.value = result.data
  } catch (error) {
    showToast(error.message)
  } finally {
    loading.value = false
  }
}

const selectCity = async (city) => {
  selectedCity.value = city
  selectedCollege.value = ''
  selectedBuilding.value = ''
  colleges.value = []
  buildings.value = []
  
  loading.value = true
  try {
    const result = await publicApi.getColleges(city)
    colleges.value = result.data
  } catch (error) {
    showToast(error.message)
  } finally {
    loading.value = false
  }
}

const selectCollege = async (college) => {
  selectedCollege.value = college
  selectedBuilding.value = ''
  buildings.value = []
  
  loading.value = true
  try {
    const result = await publicApi.getBuildings(selectedCity.value, college)
    buildings.value = result.data
  } catch (error) {
    showToast(error.message)
  } finally {
    loading.value = false
  }
}

const selectBuilding = (building) => {
  if (!building.state) {
    showToast('该楼栋当前休息中')
    return
  }
  selectedBuilding.value = building.building
  
  confirmLocation()
}

const confirmLocation = async () => {
  loading.value = true
  try {
    const areas = await publicApi.getBuildings(selectedCity.value, selectedCollege.value)
    const area = areas.find(a => a.building === selectedBuilding.value)
    
    if (area) {
      userStore.setAreaId(area.aid)
      showToast('地址选择成功')
      router.replace('/')
    }
  } catch (error) {
    showToast(error.message)
  } finally {
    loading.value = false
  }
}

const handleSearch = async (value) => {
  if (!value) return
  
  loading.value = true
  try {
    const collegeResult = await publicApi.searchCollege(value)
    const cityResult = await publicApi.searchCity(value)
    
    if (collegeResult.data.length > 0) {
      const first = collegeResult.data[0]
      selectedCity.value = first.city
      selectedCollege.value = first.college
      
      const buildingResult = await publicApi.getBuildings(first.city, first.college)
      buildings.value = buildingResult.data
    }
    
    if (cityResult.data.length > 0) {
      cities.value = cityResult.data.map(c => c.city)
    }
  } catch (error) {
    showToast(error.message)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCities()
})
</script>

<style scoped>
.select-location-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.location-content {
  padding: 10px;
}

.section {
  background-color: #fff;
  border-radius: 8px;
  margin-bottom: 10px;
  padding: 15px;
}

.section-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 15px;
  color: #333;
}

.city-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.city-item {
  padding: 8px 16px;
  background-color: #f5f5f5;
  border-radius: 4px;
  font-size: 14px;
  color: #666;
}

.city-item.active {
  background-color: #1989fa;
  color: #fff;
}

.college-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.college-item {
  padding: 12px 15px;
  background-color: #fafafa;
  border-radius: 6px;
  font-size: 15px;
  color: #333;
}

.college-item.active {
  background-color: #e8f4ff;
  color: #1989fa;
}

.building-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.building-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 15px;
  background-color: #fafafa;
  border-radius: 6px;
}

.building-item.active {
  background-color: #e8f4ff;
}

.building-item.disabled {
  opacity: 0.6;
}

.building-name {
  font-size: 15px;
  color: #333;
}

.building-status {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
}

.building-status.open {
  background-color: #e8f5e9;
  color: #07c160;
}

.building-status.closed {
  background-color: #fff3e0;
  color: #ff9800;
}
</style>
