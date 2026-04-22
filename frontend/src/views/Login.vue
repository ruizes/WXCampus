<template>
  <div class="login-page">
    <van-nav-bar title="登录" :left-arrow="true" @click-left="goBack" />
    
    <div class="login-content">
      <div class="logo-area">
        <div class="logo-placeholder">
          <span class="logo-emoji">🍊</span>
        </div>
        <h2>橘子皮校园便利店</h2>
        <p>校园生活，便捷购物</p>
      </div>
      
      <div class="login-options">
        <van-button 
          type="primary" 
          block 
          size="large" 
          class="wechat-btn"
          @click="wechatLogin"
        >
          <span class="btn-icon">💬</span>
          微信登录
        </van-button>
        
        <van-button 
          plain 
          block 
          size="large"
          @click="skipLogin"
        >
          跳过登录（仅浏览）
        </van-button>
      </div>
      
      <div class="agreement">
        <van-checkbox v-model="agreed">
          我已阅读并同意
          <span class="link" @click="showAgreement">《用户协议》</span>
          和
          <span class="link" @click="showAgreement">《隐私政策》</span>
        </van-checkbox>
      </div>
    </div>
    
    <van-popup v-model:show="showAgreementPopup" round position="bottom" :style="{ height: '70%' }">
      <div class="agreement-content">
        <h3>用户协议</h3>
        <p>欢迎使用橘子皮校园便利店服务。</p>
        <p>1. 服务说明：本平台为校园用户提供便捷的购物服务。</p>
        <p>2. 用户注册：用户需要提供真实有效的信息进行注册。</p>
        <p>3. 交易规则：所有交易均遵循平台规则，支付通过微信支付完成。</p>
        <p>4. 隐私保护：我们将严格保护用户的个人信息安全。</p>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { showToast, showConfirmDialog } from 'vant'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const agreed = ref(false)
const showAgreementPopup = ref(false)

const goBack = () => {
  router.back()
}

const wechatLogin = async () => {
  if (!agreed.value) {
    showToast('请先同意用户协议')
    return
  }
  
  const code = getQueryString('code')
  if (code) {
    try {
      await userStore.login(code)
      showToast('登录成功')
      const redirect = route.query.redirect || '/'
      router.replace(redirect)
    } catch (error) {
      showToast(error.message)
    }
  } else {
    const redirectUri = encodeURIComponent(window.location.href)
    const wechatUrl = `https://open.weixin.qq.com/connect/oauth2/authorize?appid=YOUR_APPID&redirect_uri=${redirectUri}&response_type=code&scope=snsapi_userinfo&state=6666#wechat_redirect`
    window.location.href = wechatUrl
  }
}

const skipLogin = () => {
  router.replace('/')
}

const showAgreement = () => {
  showAgreementPopup.value = true
}

const getQueryString = (name) => {
  const reg = new RegExp('(^|&)' + name + '=([^&]*)(&|$)')
  const r = window.location.search.substr(1).match(reg)
  if (r != null) return unescape(r[2])
  return null
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background-color: #fff;
}

.login-content {
  padding: 40px 20px;
}

.logo-area {
  text-align: center;
  margin-bottom: 60px;
}

.logo-placeholder {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: linear-gradient(135deg, #1989fa 0%, #4a76a8 100%);
  margin: 0 auto 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-emoji {
  font-size: 50px;
}

.logo-area h2 {
  font-size: 24px;
  color: #333;
  margin-bottom: 10px;
}

.logo-area p {
  font-size: 14px;
  color: #999;
}

.login-options {
  padding: 0 20px;
}

.wechat-btn {
  background-color: #07c160 !important;
  border-color: #07c160 !important;
}

.btn-icon {
  font-size: 20px;
  vertical-align: middle;
  margin-right: 8px;
}

.agreement {
  margin-top: 30px;
  padding: 0 20px;
  font-size: 12px;
  color: #666;
}

.link {
  color: #1989fa;
}

.agreement-content {
  padding: 20px;
}

.agreement-content h3 {
  font-size: 18px;
  margin-bottom: 20px;
}

.agreement-content p {
  font-size: 14px;
  line-height: 1.8;
  color: #666;
  margin-bottom: 10px;
}
</style>
