<template>
  <div class="search-page">
    <van-nav-bar title="搜索商品" :left-arrow="true" @click-left="goBack">
      <template #title>
        <van-search 
          v-model="keyword" 
          placeholder="搜索商品" 
          :show-action="false"
          @search="handleSearch"
          @cancel="goBack"
        />
      </template>
    </van-nav-bar>
    
    <div v-if="searchResults.length > 0" class="search-results">
      <div v-for="item in searchResults" :key="item.iid" class="search-item" @click="goToDetail(item)">
        <img :src="item.icon" class="item-img" />
        <div class="item-info">
          <div class="item-name">{{ item.iname }}</div>
          <div class="item-price">¥{{ item.price }}</div>
          <div class="item-sales">销量：{{ item.sales }}</div>
        </div>
      </div>
    </div>
    
    <van-empty v-else description="暂无搜索结果" />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { indexApi } from '../api'
import { showToast } from 'vant'

const router = useRouter()
const userStore = useUserStore()

const keyword = ref('')
const searchResults = ref([])

const goBack = () => {
  router.back()
}

const handleSearch = async (value) => {
  if (!value) return
  
  try {
    const result = await indexApi.searchItems(userStore.areaId, value)
    searchResults.value = result.data || []
  } catch (error) {
    showToast(error.message)
  }
}

const goToDetail = (item) => {
  router.push({ path: '/', query: { itemId: item.iid } })
}
</script>

<style scoped>
.search-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.search-results {
  padding: 10px;
}

.search-item {
  display: flex;
  background-color: #fff;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 10px;
}

.item-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
}

.item-info {
  flex: 1;
  padding-left: 15px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.item-name {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 5px;
}

.item-price {
  font-size: 16px;
  color: #ee0a24;
  font-weight: 500;
  margin-bottom: 5px;
}

.item-sales {
  font-size: 12px;
  color: #999;
}
</style>
