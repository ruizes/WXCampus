<template>
  <div class="shop-page">
    <van-nav-bar title="购物车" :left-arrow="true" @click-left="goBack" />
    
    <div v-if="cartItems.length > 0" class="cart-content">
      <div class="cart-list">
        <div v-for="item in cartItems" :key="item.iid" class="cart-item">
          <img :src="item.icon" class="item-img" />
          <div class="item-info">
            <div class="item-name">{{ item.iname }}</div>
            <div class="item-price">¥{{ item.price }}</div>
            <div class="quantity-controls">
              <van-stepper 
                v-model="item.num" 
                :min="0" 
                :max="item.restNum"
                @change="handleQuantityChange(item)"
              />
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <van-empty v-else description="购物车为空" />
    
    <div v-if="cartItems.length > 0" class="cart-footer">
      <div class="total-info">
        <span class="total-text">合计：</span>
        <span class="total-price">¥{{ totalMoney.toFixed(2) }}</span>
      </div>
      <van-button type="danger" class="checkout-btn" @click="goToCheckout">
        去结算 ({{ totalNum }})
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore, useCartStore } from '../stores/user'
import { shopApi } from '../api'
import { showToast } from 'vant'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const cartItems = ref([])
const totalNum = ref(0)
const totalMoney = ref(0)

const goBack = () => {
  router.back()
}

const loadCart = async () => {
  try {
    const result = await shopApi.getCart(userStore.areaId)
    cartItems.value = result.data.items || []
    totalNum.value = result.data.totalNum || 0
    totalMoney.value = result.data.totalMoney || 0
  } catch (error) {
    showToast(error.message)
  }
}

const handleQuantityChange = async (item) => {
  try {
    if (item.num > 0) {
      await shopApi.addToCart(item.iid, 0)
    } else {
      await shopApi.addToCart(item.iid, 1)
    }
    await loadCart()
  } catch (error) {
    showToast(error.message)
  }
}

const goToCheckout = () => {
  if (totalNum.value <= 0) {
    showToast('请先选择商品')
    return
  }
  router.push('/order-confirm')
}

onMounted(() => {
  loadCart()
})
</script>

<style scoped>
.shop-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 60px;
}

.cart-content {
  padding: 10px;
}

.cart-list {
  background-color: #fff;
  border-radius: 8px;
  padding: 15px;
}

.cart-item {
  display: flex;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.cart-item:last-child {
  border-bottom: none;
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
  justify-content: space-between;
}

.item-name {
  font-size: 16px;
  font-weight: 500;
}

.item-price {
  font-size: 16px;
  color: #ee0a24;
  font-weight: 500;
}

.quantity-controls {
  display: flex;
  justify-content: flex-end;
}

.cart-footer {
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

.total-price {
  font-size: 20px;
  color: #ee0a24;
  font-weight: 500;
}

.checkout-btn {
  padding: 0 30px;
}
</style>
