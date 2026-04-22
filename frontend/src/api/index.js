import request from '../utils/request'

export const authApi = {
  login(code) {
    return request.post('/auth/login', { code })
  },
  
  getCurrentUser() {
    return request.get('/auth/me')
  },
  
  updateProfile(data) {
    return request.put('/auth/profile', data)
  }
}

export const publicApi = {
  getCities() {
    return request.get('/public/cities')
  },
  
  getColleges(city) {
    return request.get('/public/colleges', { params: { city } })
  },
  
  getBuildings(city, college) {
    return request.get('/public/buildings', { params: { city, college } })
  },
  
  searchCollege(keyword) {
    return request.get('/public/search-college', { params: { keyword } })
  },
  
  searchCity(keyword) {
    return request.get('/public/search-city', { params: { keyword } })
  },
  
  getPromotions() {
    return request.get('/public/promotions')
  }
}

export const indexApi = {
  getIndexData(areaId) {
    return request.get('/index/data', { params: { areaId } })
  },
  
  getItems(areaId, category) {
    return request.get('/index/items', { params: { areaId, category } })
  },
  
  searchItems(areaId, keyword) {
    return request.get('/index/search-items', { params: { areaId, keyword } })
  }
}

export const shopApi = {
  addToCart(iid, type) {
    return request.post('/shop/incart', null, { params: { iid, type } })
  },
  
  getCart(areaId) {
    return request.get('/shop/carts', { params: { areaId } })
  },
  
  createOrder(data) {
    return request.post('/shop/create-order', data)
  },
  
  getOrders(state) {
    return request.get('/shop/orders', { params: { state } })
  },
  
  getOrderDetail(rid) {
    return request.get(`/shop/orders/${rid}`)
  }
}

export const userApi = {
  addStar(itemId) {
    return request.post(`/user/star/${itemId}`)
  },
  
  removeStar(itemId) {
    return request.delete(`/user/star/${itemId}`)
  },
  
  getStars(areaId) {
    return request.get('/user/stars', { params: { areaId } })
  },
  
  submitAdvice(areaId, type, content) {
    return request.post('/user/advice', null, { params: { areaId, type, content } })
  },
  
  applyShop(data) {
    return request.post('/user/apply-shop', data)
  }
}
