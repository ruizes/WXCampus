<template>
  <div class="my-stars-page">
    <van-nav-bar title="我的收藏" :left-arrow="true" @click-left="goBack" />
    
    <div v-if="starItems.length > 0" class="star-list">
      <div v-for="item in starItems" :key="item.iid" class="star-item">
        <img :src="item.icon" class="item-img" />
        <div class="item-info">
          <div class="item-name">{{ item.iname }}</div>
          <div class="item-price">¥{{ item.price }}</div>
        </div>
        <van-icon name="star" color="#ff9800" @click="removeStar(item.iid)" />
      </div>
    </div>
    
    <van-empty v-else description="暂无收藏" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { userApi } from '../api'
import { showToast, showConfirmDialog } from 'vant'

const router = useRouter()
const userStore = useUserStore()

const starItems = ref([])

const goBack = () => {
  router.back()
}

const loadStars = async () => {
  try {
    const result = await userApi.getStars(userStore.areaId)
    starItems.value = result.data || []
  } catch (error) {
    showToast(error.message)
  }
}

const removeStar = async (iid) => {
  try {
    await showConfirmDialog({
      title: '提示',
      message: '确定要取消收藏吗？'
    })
    await userApi.removeStar(iid)
    showToast('已取消收藏')
    await loadStars()
  } catch (error) {
    // 用户取消
  }
}

onMounted(() => {
  loadStars()
})
</script>

<style scoped>
.my-stars-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.star-list {
  padding: 10px;
}

.star-item {
  display: flex;
  align-items: center;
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
  padding: 0 15px;
}

.item-name {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 10px;
}

.item-price {
  font-size: 16px;
  color: #ee0a24;
  font-weight: 500;
}
</style>
