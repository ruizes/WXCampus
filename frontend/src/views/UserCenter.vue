<template>
  <div class="user-center-page">
    <div class="user-header">
      <div class="user-info" v-if="userStore.isLoggedIn">
        <div class="avatar-placeholder">
          <span class="avatar-emoji">👤</span>
        </div>
        <div class="info-text">
          <div class="name">{{ userInfo?.name || userInfo?.tel || '未设置' }}</div>
          <div class="tel">{{ userInfo?.tel || '' }}</div>
        </div>
      </div>
      <div class="login-tip" v-else @click="goToLogin">
        <div class="avatar-placeholder">
          <span class="avatar-emoji">👤</span>
        </div>
        <span class="login-text">点击登录</span>
      </div>
    </div>
    
    <van-cell-group>
      <van-cell title="我的订单" is-link @click="goToOrders" />
      <van-cell title="我的收藏" is-link @click="goToStars" />
      <van-cell title="收货地址" is-link @click="goToLocation" />
    </van-cell-group>
    
    <van-cell-group>
      <van-cell title="申请开店" is-link @click="goToApplyShop" />
      <van-cell title="投诉建议" is-link @click="goToAdvice" />
      <van-cell title="关于我们" is-link />
    </van-cell-group>
    
    <div v-if="userStore.isLoggedIn" class="logout-section">
      <van-button block @click="handleLogout" type="danger" plain>
        退出登录
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { authApi } from '../api'
import { showToast, showConfirmDialog } from 'vant'

const router = useRouter()
const userStore = useUserStore()

const userInfo = ref(null)

const goToLogin = () => {
  router.push('/login')
}

const goToOrders = () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  router.push('/orders')
}

const goToStars = () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  router.push('/stars')
}

const goToLocation = () => {
  router.push('/select-location')
}

const goToApplyShop = () => {
  router.push('/apply-shop')
}

const goToAdvice = () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
}

const handleLogout = async () => {
  try {
    await showConfirmDialog({
      title: '提示',
      message: '确定要退出登录吗？'
    })
    userStore.logout()
    showToast('已退出登录')
  } catch (error) {
  }
}

const loadUserInfo = async () => {
  if (userStore.isLoggedIn) {
    try {
      const result = await authApi.getCurrentUser()
      userInfo.value = result.data
    } catch (error) {
      showToast(error.message)
    }
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.user-center-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.user-header {
  background: linear-gradient(135deg, #1989fa 0%, #4a76a8 100%);
  padding: 40px 20px;
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
}

.avatar-placeholder {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  border: 3px solid #fff;
  background-color: rgba(255,255,255,0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-emoji {
  font-size: 36px;
}

.info-text {
  margin-left: 15px;
  color: #fff;
}

.name {
  font-size: 18px;
  font-weight: 500;
  margin-bottom: 5px;
}

.tel {
  font-size: 14px;
  opacity: 0.8;
}

.login-tip {
  display: flex;
  align-items: center;
  color: #fff;
  font-size: 16px;
}

.login-text {
  margin-left: 15px;
}

.logout-section {
  padding: 20px;
}
</style>
