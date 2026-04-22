<template>
  <div class="order-confirm-page">
    <van-nav-bar title="确认订单" :left-arrow="true" @click-left="goBack" />
    
    <div class="confirm-content">
      <van-cell-group title="收货信息">
        <van-field 
          v-model="form.userName" 
          placeholder="请输入姓名" 
          label="姓名"
        />
        <van-field 
          v-model="form.room" 
          placeholder="请输入寝室号" 
          label="寝室"
        />
        <van-field 
          v-model="form.tel" 
          placeholder="请输入手机号" 
          label="电话"
          type="tel"
        />
      </van-cell-group>
      
      <van-cell-group title="商品清单">
        <div v-for="item in cartItems" :key="item.iid" class="order-item">
          <img :src="item.icon" class="item-img" />
          <div class="item-info">
            <div class="item-name">{{ item.iname }}</div>
            <div class="item-price">¥{{ item.price }} × {{ item.num }}</div>
          </div>
        </div>
      </van-cell-group>
      
      <van-cell-group title="订单备注">
        <van-field 
          v-model="form.inform" 
          type="textarea"
          placeholder="选填，请输入备注信息"
          rows="2"
        />
      </van-cell-group>
      
      <div class="order-summary">
        <div class="summary-row">
          <span>商品金额</span>
          <span>¥{{ totalMoney.toFixed(2) }}</span>
        </div>
        <div class="summary-row" v-if="totalMoney >= 15">
          <span>满减优惠</span>
          <span class="discount">-¥2.00</span>
        </div>
        <div class="summary-row total">
          <span>实付金额</span>
          <span class="total-price">¥{{ payMoney.toFixed(2) }}</span>
        </div>
      </div>
    </div>
    
    <div class="confirm-footer">
      <div class="total-info">
        <span class="total-text">实付：</span>
        <span class="total-price">¥{{ payMoney.toFixed(2) }}</span>
      </div>
      <van-button type="danger" class="pay-btn" @click="submitOrder" :loading="submitting">
        立即支付
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore, useCartStore } from '../stores/user'
import { shopApi } from '../api'
import { showToast, showConfirmDialog } from 'vant'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const submitting = ref(false)
const cartItems = ref([])
const totalMoney = ref(0)

const form = ref({
  userName: '',
  room: '',
  tel: '',
  inform: ''
})

const payMoney = computed(() => {
  if (totalMoney.value >= 15) {
    return totalMoney.value - 2
  }
  return totalMoney.value
})

const goBack = () => {
  router.back()
}

const loadCart = async () => {
  try {
    const result = await shopApi.getCart(userStore.areaId)
    cartItems.value = result.data.items || []
    totalMoney.value = result.data.totalMoney || 0
    
    if (userStore.userInfo) {
      form.value.userName = userStore.userInfo.name || ''
      form.value.room = userStore.userInfo.room || ''
      form.value.tel = userStore.userInfo.tel || ''
    }
  } catch (error) {
    showToast(error.message)
  }
}

const submitOrder = async () => {
  if (!form.value.userName) {
    showToast('请输入姓名')
    return
  }
  if (!form.value.room) {
    showToast('请输入寝室号')
    return
  }
  if (!form.value.tel) {
    showToast('请输入手机号')
    return
  }

  submitting.value = true
  try {
    const request = {
      locationId: userStore.areaId,
      userName: form.value.userName,
      room: form.value.room,
      tel: form.value.tel,
      inform: form.value.inform,
      itemIds: cartItems.value.map(item => item.iid),
      quantities: cartItems.value.map(item => item.num)
    }

    const result = await shopApi.createOrder(request)
    
    showToast('订单创建成功')
    cartStore.clearCart()
    
    router.replace('/orders')
  } catch (error) {
    showToast(error.message)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadCart()
})
</script>

<style scoped>
.order-confirm-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 60px;
}

.confirm-content {
  padding: 10px;
}

.order-item {
  display: flex;
  padding: 10px 15px;
  border-bottom: 1px solid #f0f0f0;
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
  font-size: 15px;
  font-weight: 500;
  margin-bottom: 5px;
}

.item-price {
  font-size: 14px;
  color: #666;
}

.order-summary {
  background-color: #fff;
  border-radius: 8px;
  padding: 15px;
  margin-top: 10px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
  color: #666;
}

.summary-row.total {
  padding-top: 12px;
  margin-top: 10px;
  border-top: 1px solid #f0f0f0;
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.discount {
  color: #ee0a24;
}

.total-price {
  color: #ee0a24;
  font-size: 18px;
}

.confirm-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  padding: 10px 15px;
  box-shadow: 0 -2px 10px rgba(0,0,0,0.05);
}

.total-info {
  display: flex;
  align-items: baseline;
}

.total-text {
  font-size: 14px;
  color: #666;
}

.pay-btn {
  padding: 0 30px;
}
</style>
