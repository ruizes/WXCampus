import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '../api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userId = ref(localStorage.getItem('userId') || '')
  const userInfo = ref(null)
  const areaId = ref(localStorage.getItem('areaId') || 1)

  const isLoggedIn = computed(() => !!token.value)

  async function login(code) {
    const result = await authApi.login(code)
    token.value = result.data.token
    userId.value = result.data.user.uid
    userInfo.value = result.data.user
    
    localStorage.setItem('token', result.data.token)
    localStorage.setItem('userId', result.data.user.uid)
  }

  async function fetchUserInfo() {
    const result = await authApi.getCurrentUser()
    userInfo.value = result.data
  }

  function logout() {
    token.value = ''
    userId.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
  }

  function setAreaId(id) {
    areaId.value = id
    localStorage.setItem('areaId', id)
  }

  return {
    token,
    userId,
    userInfo,
    areaId,
    isLoggedIn,
    login,
    fetchUserInfo,
    logout,
    setAreaId
  }
})

export const useCartStore = defineStore('cart', () => {
  const cartItems = ref([])
  const totalNum = ref(0)
  const totalMoney = ref(0)

  function updateCart(data) {
    cartItems.value = data.items || []
    totalNum.value = data.totalNum || 0
    totalMoney.value = data.totalMoney || 0
  }

  function clearCart() {
    cartItems.value = []
    totalNum.value = 0
    totalMoney.value = 0
  }

  return {
    cartItems,
    totalNum,
    totalMoney,
    updateCart,
    clearCart
  }
})

export const useAreaStore = defineStore('area', () => {
  const areaInfo = ref(null)
  const cities = ref([])
  const colleges = ref([])
  const buildings = ref([])
  const selectedCity = ref('')
  const selectedCollege = ref('')
  const selectedBuilding = ref('')

  function setAreaInfo(info) {
    areaInfo.value = info
  }

  function setCities(list) {
    cities.value = list
  }

  function setColleges(list) {
    colleges.value = list
  }

  function setBuildings(list) {
    buildings.value = list
  }

  return {
    areaInfo,
    cities,
    colleges,
    buildings,
    selectedCity,
    selectedCollege,
    selectedBuilding,
    setAreaInfo,
    setCities,
    setColleges,
    setBuildings
  }
})
