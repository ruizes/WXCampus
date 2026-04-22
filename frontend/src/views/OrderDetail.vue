<template>
  <div class="order-detail-page">
    <van-nav-bar title="订单详情" :left-arrow="true" @click-left="goBack" />
    
    <van-loading v-if="loading" type="spinner" class="loading" />
    
    <div v-else-if="order" class="order-detail">
      <div class="status-section">
        <div class="status-icon">
          <van-icon :name="getStatusIcon(order.state)" :color="getStatusColor(order.state)" size="40" />
        </div>
        <div class="status-text">
          <div class="title">{{ getStatusText(order.state) }}</div>
          <div class="sub-text" v-if="order.state === 0">订单正在配送中</div>
          <div class="sub-text" v-else-if="order.state === 1">订单已完成</div>
        </div>
      </div>
      
      <van-cell-group title="收货信息">
        <van-cell title="收货人" :value="userInfo?.name || '未填写'" />
        <van-cell title="联系电话" :value="userInfo?.tel || '未填写'" />
        <van-cell title="收货地址" :value="order.room" />
      </van-cell-group>
      
      <van-cell-group title="订单信息">
        <van-cell title="订单号" :value="order.tradeNo" />
        <van-cell title="下单时间" :value="formatTime(order.addedDate, order.addedTime)" />
        <van-cell title="备注" :value="order.inform || '无'" />
      </van-cell-group>
      
      <van-cell-group title="商品清单">
        <div v-for="item in order.items" :key="item.itemId" class="order-item">
          <img :src="item.itemIcon" class="item-img" />
          <div class="item-info">
            <div class="item-name">{{ item.itemName }}</div>
            <div class="item-price">¥{{ item.price }} × {{ item.orderNum }}</div>
          </div>
        </div>
      </van-cell-group>
      
      <van-cell-group title="订单金额">
        <van-cell title="商品金额">
          <template #value>
            ¥{{ getTotalMoney(order).toFixed(2) }}
          </template>
        </van-cell>
        <van-cell v-if="getTotalMoney(order) >= 15" title="满减优惠">
          <template #value class="discount">
            -¥2.00
          </template>
        </van-cell>
        <van-cell title="实付金额">
          <template #value class="total-price">
            ¥{{ order.totalMoney.toFixed(2) }}
          </template>
        </van-cell>
      </van-cell-group>
      
      <div class="bottom-actions" v-if="order.state === 0">
        <van-button type="primary" block @click="contactSeller">联系卖家</van-button>
      </div>
    </div>
    
    <van-empty v-else description="订单不存在" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { shopApi, authApi } from '../api'
import { showToast } from 'vant'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const order = ref(null)
const userInfo = ref(null)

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

const getStatusText = (state) => {
  return stateMap[state] || '未知'
}

const getStatusColor = (state) => {
  return stateColorMap[state] || '#999'
}

const getStatusIcon = (state) => {
  if (state === 0) return 'cluster-o'
  if (state === 1) return 'checked'
  return 'clock-o'
}

const getTotalMoney = (order) => {
  const base = order.items?.reduce((sum, item) => sum + (item.price || 0) * (item.orderNum || 0), 0) || 0
  if (base >= 15) {
    return base + 2
  }
  return base
}

const formatTime = (date, time) => {
  if (!date) return ''
  return `${date} ${time?.substring(0, 5) || ''}`
}

const goBack = () => {
  router.back()
}

const contactSeller = () => {
  showToast('请拨打客服电话')
}

const loadOrderDetail = async () => {
  const rid = route.params.rid
  if (!rid) {
    router.back()
    return
  }

  loading.value = true
  try {
    const result = await shopApi.getOrderDetail(rid)
    order.value = result.data
  } catch (error) {
    showToast(error.message)
  } finally {
    loading.value = false
  }
}

const loadUserInfo = async () => {
  try {
    const result = await authApi.getCurrentUser()
    userInfo.value = result.data
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

onMounted(() => {
  loadOrderDetail()
  loadUserInfo()
})
</script>

<style scoped>
.order-detail-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 20px;
}

.loading {
  display: flex;
  justify-content: center;
  padding: 40px;
}

.status-section {
  display: flex;
  align-items: center;
  background-color: #fff;
  padding: 20px 15px;
  margin-bottom: 10px;
}

.status-icon {
  margin-right: 15px;
}

.status-text .title {
  font-size: 18px;
  font-weight: 500;
  color: #333;
  margin-bottom: 5px;
}

.status-text .sub-text {
  font-size: 13px;
  color: #999;
}

.order-item {
  display: flex;
  padding: 12px 15px;
}

.order-item:not(:last-child) {
  border-bottom: 1px solid #f0f0f0;
}

.item-img {
  width: 70px;
  height: 70px;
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
  font-size: 15px;
  color: #333;
  margin-bottom: 8px;
}

.item-price {
  font-size: 14px;
  color: #666;
}

.discount {
  color: #ee0a24;
}

.total-price {
  font-size: 18px;
  color: #ee0a24;
  font-weight: 500;
}

.bottom-actions {
  padding: 15px;
  margin-top: 10px;
}
</style>
