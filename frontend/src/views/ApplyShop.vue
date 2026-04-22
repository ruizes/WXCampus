<template>
  <div class="apply-shop-page">
    <van-nav-bar title="申请开店" :left-arrow="true" @click-left="goBack" />
    
    <div class="apply-content">
      <van-cell-group>
        <van-field 
          v-model="form.name" 
          placeholder="请输入姓名" 
          label="姓名"
        />
        <van-field 
          v-model="form.tel" 
          placeholder="请输入手机号" 
          label="手机号"
          type="tel"
        />
        <van-field 
          v-model="form.city" 
          placeholder="请输入城市" 
          label="城市"
        />
        <van-field 
          v-model="form.college" 
          placeholder="请输入学校" 
          label="学校"
        />
        <van-field 
          v-model="form.building" 
          placeholder="请输入楼栋" 
          label="楼栋"
        />
        <van-field 
          v-model="form.vcode" 
          placeholder="请输入验证码" 
          label="验证码"
        >
          <template #right-icon>
            <span class="code-btn" @click="sendCode">{{ codeText }}</span>
          </template>
        </van-field>
      </van-cell-group>
      
      <div class="agreement">
        <van-checkbox v-model="agreed">
          我已阅读并同意
          <span class="link">《申请开店协议》</span>
        </van-checkbox>
      </div>
      
      <van-button 
        type="primary" 
        block 
        class="submit-btn"
        @click="submitApply"
        :loading="submitting"
      >
        提交申请
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '../api'
import { showToast } from 'vant'

const router = useRouter()

const submitting = ref(false)
const agreed = ref(false)
const countdown = ref(0)

const form = ref({
  name: '',
  tel: '',
  city: '',
  college: '',
  building: '',
  vcode: ''
})

const codeText = computed(() => {
  if (countdown.value > 0) {
    return `${countdown.value}s`
  }
  return '获取验证码'
})

const goBack = () => {
  router.back()
}

const sendCode = () => {
  if (!form.value.tel) {
    showToast('请输入手机号')
    return
  }
  if (countdown.value > 0) return
  
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
  
  showToast('验证码已发送')
}

const submitApply = async () => {
  if (!form.value.name) {
    showToast('请输入姓名')
    return
  }
  if (!form.value.tel) {
    showToast('请输入手机号')
    return
  }
  if (!form.value.city) {
    showToast('请输入城市')
    return
  }
  if (!form.value.college) {
    showToast('请输入学校')
    return
  }
  if (!form.value.building) {
    showToast('请输入楼栋')
    return
  }
  if (!form.value.vcode) {
    showToast('请输入验证码')
    return
  }
  if (!agreed.value) {
    showToast('请先同意协议')
    return
  }

  submitting.value = true
  try {
    await userApi.applyShop(form.value)
    showToast('申请提交成功')
    router.back()
  } catch (error) {
    showToast(error.message)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.apply-shop-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.apply-content {
  padding: 10px;
}

.code-btn {
  font-size: 14px;
  color: #1989fa;
}

.agreement {
  padding: 15px;
  font-size: 12px;
  color: #666;
}

.link {
  color: #1989fa;
}

.submit-btn {
  margin: 20px 10px;
}
</style>
