<template>
  <div class="index-page">
    <div class="top-bar" v-if="areaInfo">
      <div class="top-left">
        <img src="/logo.jpg" alt="logo" class="logo" />
      </div>
      <div class="top-center" @click="goToSelectLocation">
        <div class="select-address">选择地址 ></div>
        <div class="address-text">
          {{ areaInfo.college }}-{{ areaInfo.building }}
        </div>
      </div>
      <div class="top-right">
        <img src="/user-center.png" @click="goToUserCenter" class="icon" />
        <img src="/search.png" @click="goToSearch" class="icon" />
      </div>
    </div>

    <div class="banner" v-if="advertisements.length > 0">
      <van-swipe :autoplay="3000" indicator-color="#fff">
        <van-swipe-item v-for="(ad, index) in advertisements" :key="index">
          <img :src="ad.img" class="banner-img" />
        </van-swipe-item>
      </van-swipe>
    </div>

    <div class="shop-info" v-if="areaInfo">
      <div class="info-item">
        <div class="time">
          {{ formatTime(areaInfo.startTime) }} -- {{ formatTime(areaInfo.endTime) }}
        </div>
        <div class="label">营业时间</div>
      </div>
      <div class="info-item">
        <div class="notice">{{ manager?.say || '暂无公告' }}</div>
        <div class="label">公告</div>
      </div>
      <div class="info-item">
        <div class="status" :class="areaInfo.state ? 'open' : 'closed'">
          <img :src="areaInfo.state ? '/open.png' : '/closed.png'" />
          <span>{{ areaInfo.state ? '营业中' : '休息中' }}</span>
        </div>
      </div>
    </div>

    <div class="category-list">
      <div 
        v-for="category in categories" 
        :key="category"
        class="category-item"
        @click="toggleCategory(category)"
      >
        <span class="category-icon">
          <img :src="getCategoryIcon(category)" />
        </span>
        <span class="category-name">{{ category }}</span>
        <span class="arrow">
          <img :src="expandedCategories.includes(category) ? '/arrow-down.png' : '/arrow-right.png'" />
        </span>
      </div>
      
      <div v-if="expandedCategories.includes(category)" class="item-list" v-for="category in categories" :key="'items-' + category">
        <div v-for="item in getItemsByCategory(category)" :key="item.iid" class="item-card">
          <img :src="item.icon" class="item-img" />
          <div class="item-info">
            <div class="item-name">{{ item.iname }}</div>
            <div class="item-sales">销量：{{ item.sales }}</div>
            <div class="item-price">¥{{ item.price }}</div>
          </div>
          <div class="item-actions">
            <img src="/star.png" class="action-icon" @click="addStar(item.iid)" />
            <div class="quantity-controls">
              <img 
                :src="getCartQuantity(item.iid) > 0 ? '/minus-active.png' : '/minus.png'" 
                class="action-icon"
                @click="decreaseQuantity(item)"
              />
              <span class="quantity" v-if="getCartQuantity(item.iid) > 0">{{ getCartQuantity(item.iid) }}</span>
              <img 
                :src="item.restNum > 0 ? '/plus-active.png' : '/plus-disabled.png'" 
                class="action-icon"
                @click="increaseQuantity(item)"
              />
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="cart-float" v-if="cartStore.totalNum > 0" @click="goToShop">
      <img src="/cart.png" class="cart-icon" />
      <span class="cart-badge">{{ cartStore.totalNum }}</span>
    </div>

    <van-tabbar v-model="activeTab">
      <van-tabbar-item name="home" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item name="order" icon="orders-o">订单</van-tabbar-item>
      <van-tabbar-item name="user" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore, useCartStore, useAreaStore } from '../stores/user'
import { indexApi, publicApi, shopApi, userApi } from '../api'
import { showToast, showConfirmDialog } from 'vant'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()
const areaStore = useAreaStore()

const activeTab = ref('home')
const areaInfo = ref(null)
const manager = ref(null)
const advertisements = ref([])
const categories = ref([])
const items = ref([])
const expandedCategories = ref([])
const cartItems = ref(new Map())

const getItemsByCategory = (category) => {
  return items.value.filter(item => item.category === category)
}

const getCartQuantity = (iid) => {
  return cartItems.value.get(iid) || 0
}

const getCategoryIcon = (category) => {
  const icons = {
    '解渴': '/drink.png',
    '解馋': '/snack.png',
    '充饥': '/food.png',
    '热门': '/hot.png'
  }
  return icons[category] || '/food.png'
}

const formatTime = (time) => {
  if (!time) return ''
  return time.substring(0, 5)
}

const toggleCategory = (category) => {
  const index = expandedCategories.value.indexOf(category)
  if (index > -1) {
    expandedCategories.value.splice(index, 1)
  } else {
    expandedCategories.value.push(category)
    loadItems(category)
  }
}

const loadItems = async (category) => {
  try {
    const result = await indexApi.getItems(userStore.areaId, category)
    result.data.forEach(item => {
      const existingIndex = items.value.findIndex(i => i.iid === item.iid)
      if (existingIndex > -1) {
        items.value[existingIndex] = item
      } else {
        items.value.push(item)
      }
    })
  } catch (error) {
    showToast(error.message)
  }
}

const increaseQuantity = async (item) => {
  if (item.restNum <= getCartQuantity(item.iid)) {
    showToast('库存不足')
    return
  }
  try {
    await shopApi.addToCart(item.iid, 0)
    cartItems.value.set(item.iid, getCartQuantity(item.iid) + 1)
    updateCartTotal()
  } catch (error) {
    showToast(error.message)
  }
}

const decreaseQuantity = async (item) => {
  if (getCartQuantity(item.iid) <= 0) return
  try {
    await shopApi.addToCart(item.iid, 1)
    cartItems.value.set(item.iid, getCartQuantity(item.iid) - 1)
    if (getCartQuantity(item.iid) <= 0) {
      cartItems.value.delete(item.iid)
    }
    updateCartTotal()
  } catch (error) {
    showToast(error.message)
  }
}

const updateCartTotal = () => {
  let totalNum = 0
  let totalMoney = 0
  cartItems.value.forEach((num, iid) => {
    const item = items.value.find(i => i.iid === iid)
    if (item) {
      totalNum += num
      totalMoney += item.price * num
    }
  })
  cartStore.totalNum = totalNum
  cartStore.totalMoney = totalMoney
}

const addStar = async (iid) => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  try {
    await userApi.addStar(iid)
    showToast('收藏成功')
  } catch (error) {
    showToast(error.message)
  }
}

const goToSelectLocation = () => {
  router.push('/select-location')
}

const goToUserCenter = () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
  } else {
    router.push('/user')
  }
}

const goToSearch = () => {
  router.push('/search')
}

const goToShop = () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
  } else {
    router.push('/shop')
  }
}

const loadIndexData = async () => {
  try {
    const result = await indexApi.getIndexData(userStore.areaId)
    areaInfo.value = result.data.area
    manager.value = result.data.manager
    advertisements.value = result.data.advertisements
    categories.value = result.data.categories
    
    if (categories.value.length > 0) {
      expandedCategories.value = [categories.value[0]]
      loadItems(categories.value[0])
    }
  } catch (error) {
    showToast(error.message)
  }
}

onMounted(() => {
  loadIndexData()
})
</script>

<style scoped>
.index-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 50px;
}

.top-bar {
  display: flex;
  align-items: center;
  background-color: #fff;
  padding: 10px 15px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.top-left .logo {
  height: 50px;
}

.top-center {
  flex: 1;
  padding: 0 15px;
}

.select-address {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.address-text {
  font-size: 16px;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.top-right {
  display: flex;
  gap: 15px;
}

.icon {
  width: 28px;
  height: 28px;
}

.banner-img {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.shop-info {
  display: flex;
  background-color: #fff;
  padding: 15px;
  margin-bottom: 10px;
}

.info-item {
  flex: 1;
  text-align: center;
}

.info-item:not(:last-child) {
  border-right: 1px solid #eee;
}

.time, .notice {
  font-size: 14px;
  color: #333;
  margin-bottom: 5px;
}

.label {
  font-size: 12px;
  color: #999;
}

.status {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  font-size: 14px;
}

.status img {
  width: 20px;
  height: 20px;
}

.status.open span {
  color: #07c160;
}

.status.closed span {
  color: #999;
}

.category-list {
  background-color: #fff;
}

.category-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.category-icon img {
  width: 30px;
  height: 30px;
  margin-right: 10px;
}

.category-name {
  flex: 1;
  font-size: 16px;
  font-weight: 500;
}

.arrow img {
  width: 20px;
  height: 20px;
}

.item-list {
  background-color: #fafafa;
  padding: 10px;
}

.item-card {
  display: flex;
  background-color: #fff;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 10px;
}

.item-img {
  width: 100px;
  height: 100px;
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
  margin-bottom: 5px;
}

.item-sales {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.item-price {
  font-size: 18px;
  color: #ee0a24;
  font-weight: 500;
}

.item-actions {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.action-icon {
  width: 28px;
  height: 28px;
}

.quantity-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}

.quantity {
  font-size: 16px;
  font-weight: 500;
  min-width: 20px;
  text-align: center;
}

.cart-float {
  position: fixed;
  bottom: 70px;
  left: 20px;
  z-index: 1000;
}

.cart-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background-color: #fff;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}

.cart-badge {
  position: absolute;
  top: -5px;
  right: -5px;
  width: 24px;
  height: 24px;
  line-height: 24px;
  text-align: center;
  background-color: #ee0a24;
  color: #fff;
  border-radius: 50%;
  font-size: 12px;
}
</style>
