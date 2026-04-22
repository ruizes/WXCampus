import Index from '../views/Index.vue'
import Login from '../views/Login.vue'
import SelectLocation from '../views/SelectLocation.vue'
import Shop from '../views/Shop.vue'
import OrderConfirm from '../views/OrderConfirm.vue'
import OrderList from '../views/OrderList.vue'
import OrderDetail from '../views/OrderDetail.vue'
import UserCenter from '../views/UserCenter.vue'
import MyStars from '../views/MyStars.vue'
import ApplyShop from '../views/ApplyShop.vue'
import Search from '../views/Search.vue'
import NotFound from '../views/NotFound.vue'

const routes = [
  {
    path: '/',
    name: 'Index',
    component: Index,
    meta: { title: '首页' }
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { title: '登录' }
  },
  {
    path: '/select-location',
    name: 'SelectLocation',
    component: SelectLocation,
    meta: { title: '选择地址' }
  },
  {
    path: '/shop',
    name: 'Shop',
    component: Shop,
    meta: { title: '购物车', requiresAuth: true }
  },
  {
    path: '/order-confirm',
    name: 'OrderConfirm',
    component: OrderConfirm,
    meta: { title: '确认订单', requiresAuth: true }
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: OrderList,
    meta: { title: '我的订单', requiresAuth: true }
  },
  {
    path: '/orders/:rid',
    name: 'OrderDetail',
    component: OrderDetail,
    meta: { title: '订单详情', requiresAuth: true }
  },
  {
    path: '/user',
    name: 'UserCenter',
    component: UserCenter,
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/stars',
    name: 'MyStars',
    component: MyStars,
    meta: { title: '我的收藏', requiresAuth: true }
  },
  {
    path: '/apply-shop',
    name: 'ApplyShop',
    component: ApplyShop,
    meta: { title: '申请开店' }
  },
  {
    path: '/search',
    name: 'Search',
    component: Search,
    meta: { title: '搜索商品' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: NotFound,
    meta: { title: '页面不存在' }
  }
]

export default routes
