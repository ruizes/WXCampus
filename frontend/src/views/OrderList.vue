<template>
  <div class="order-list-page">
    <van-nav-bar title="我的订单" :left-arrow="true" @click-left="goBack" />
    
    <van-tabs v-model:active="activeTab" @change="onTabChange">
      <van-tab title="全部" name="all">
        <div class="order-list">
          <div 
            v-for="order in orders" 
            :key="order.rid" 
            class="order-card"
            @click="goToDetail(order.rid)"
          >
            <div class="order-header">
              <span class="order-no">订单号：{{ order.tradeNo }}</span>
              <span class="order-status" :style="{ color: getStateColor(order.state) }">
                {{ getStateText(order.state) }}
              </span>
            </div>
            <div class="order-items">
              <div v-for="item in order.items" :key="item.itemId" class="order-item">
                <img :src="item.itemIcon" class="item-img" />
                <div class="item-info">
                  <div class="item-name">{{ item.itemName }}</div>
                  <div class="item-price">¥{{ item.price }} × {{ item.orderNum }}</div>
                </div>
              </div>
            </div>
            <div class="order-footer">
              <span class="order-time">{{ formatTime(order.addedDate, order.addedTime) }}</span>
              <span class="order-total">共{{ getTotalNum(order) }}件 实付：<span class="price">¥{{ order.totalMoney.toFixed(2) }}</span></span>
            </div>
          </div>
          
          <van-empty v-if="orders.length === 0 && !loading" description="暂无订单" />
        </div>
      </van-tab>
      
      <van-tab title="待配送" name="pending">
        <div class="order-list">
          <div 
            v-for="order in orders" 
            :key="order.rid" 
            class="order-card"
            @click="goToDetail(order.rid)"
          >
            <div class="order-header">
              <span class="order-no">订单号：{{ order.tradeNo }}</span>
              <span class="order-status" style="color: #1989fa">待配送</span>
            </div>
            <div class="order-items">
              <div v-for="item in order.items" :key="item.itemId" class="order-item">
                <img :src="item.itemIcon" class="item-img" />
                <div class="item-info">
                  <div class="item-name">{{ item.itemName }}</div>
                  <div class="item-price">¥{{ item.price }} × {{ item.orderNum }}</div>
                </div>
              </div>
            </div>
            <div class="order-footer">
              <span class="order-time">{{ formatTime(order.addedDate, order.addedTime) }}</span>
              <span class="order-total">共{{ getTotalNum(order) }}件 实付：<span class="price">¥{{ order.totalMoney.toFixed(2) }}</span></span>
            </div>
          </div>
          
          <van-empty v-if="orders.length === 0 && !loading" description="暂无待配送订单" />
        </div>
      </van-tab>
      
      <van-tab title="已完成" name="completed">
        <div class="order-list">
          <div 
            v-for="order in orders" 
            :key="order.rid" 
            class="order-card"
            @click="goToDetail(order.rid)"
          >
            <div class="order-header">
              <span class="order-no">订单号：{{ order.tradeNo }}</span>
              <span class="order-status" style="color: #07c160">已完成</span>
            </div>
            <div class="order-items">
              <div v-for="item in order.items" :key="item.itemId" class="order-item">
                <img :src="item.itemIcon" class="item-img" />
                <div class="item-info">
                  <div class="item-name">{{ item.itemName }}</div>
                  <div class="item-price">¥{{ item.price }} × {{ item.orderNum }}</div>
                </div>
              </div>
            </div>
            <div class="order-footer">
              <span class="order-time">{{ formatTime(order.addedDate, order.addedTime) }}</span>
              <span class="order-total">共{{ getTotalNum(order) }}件 实付：<span class="price">¥{{ order.totalMoney.toFixed(2) }}</span></span>
            </div>
          </div>
          
          <van-empty v-if="orders.length === 0 && !loading" description="暂无已完成订单" />
        </div>
      </van-tab>
    </van-tabs>
    
    <van-loading v-if="loading" type="spinner" class="loading" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { shopApi } from '../api'
import { showToast } from 'vant'

const router = useRouter()

const activeTab = ref('all')
const orders = ref([])
const loading = ref(false)

const stateMap = {
  0: '待配送',
  1: '已完成',
  2: '待支付'
}

const stateColorMap = {
  0: '#1989fa',
  1: '#07c160',
  2: '#ff9800'
}

const getStateText = (state) => {
  return stateMap[state] || '未知'
}

const getStateColor = (state) => {
  return stateColorMap[state] || '#999'
}

const getTotalNum = (order) => {
  return order.items?.reduce((sum, item) => sum + (item.orderNum || 0), 0) || 0
}

const formatTime = (date, time) => {
  if (!date) return ''
  return `${date} ${time?.substring(0, 5) || ''}`
}

const goBack = () => {
  router.back()
}

const goToDetail = (rid) => {
  router.push(`/orders/${rid}`)
}

const loadOrders = async () => {
  let state = null
  if (activeTab.value === 'pending') {
    state = 0
  } else if (activeTab.value === 'completed') {
    state = 1
  }

  loading.value = true
  try {
    const result = await shopApi.getOrders(state)
    orders.value = result.data || []
  } catch (error) {
    showToast(error.message)
  } finally {
    loading.value = false
  }
}

const onTabChange = () => {
  loadOrders()
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.order-list-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.order-list {
  padding: 10px;
}

.order-card {
  background-color: #fff;
  border-radius: 8px;
  margin-bottom: 10px;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  padding: 12px 15px;
  border-bottom: 1px solid #f0f0f0;
}

.order-no {
  font-size: 13px;
  color: #666;
}

.order-status {
  font-size: 14px;
  font-weight: 500;
}

.order-items {
  padding: 10px 15px;
}

.order-item {
  display: flex;
  padding: 8px 0;
}

.order-item:not(:last-child) {
  border-bottom: 1px solid #f5f5f5;
}

.item-img {
  width: 60px;
  height: 60px;
  border-radius: 6px;
  object-fit: cover;
}

.item-info {
  flex: 1;
  padding-left: 12px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.item-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 5px;
}

.item-price {
  font-size: 13px;
  color: #666;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 15px;
  border-top: 1px solid #f0f0f0;
  background-color: #fafafa;
}

.order-time {
  font-size: 12px;
  color: #999;
}

.order-total {
  font-size: 13px;
  color: #333;
}

.order-total .price {
  font-size: 16px;
  color: #ee0a24;
  font-weight: 500;
}

.loading {
  display: flex;
  justify-content: center;
  padding: 20px;
}
</style>
