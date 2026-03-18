import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Index',
    component: () => import('../pages/index/index.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/studio/list',
    name: 'StudioList',
    component: () => import('../pages/studio/list.vue'),
    meta: { title: '场景列表' }
  },
  {
    path: '/studio/detail/:id',
    name: 'StudioDetail',
    component: () => import('../pages/studio/detail.vue'),
    meta: { title: '场景详情' }
  },
  {
    path: '/booking/calendar',
    name: 'BookingCalendar',
    component: () => import('../pages/booking/calendar.vue'),
    meta: { title: '预约日历' }
  },
  {
    path: '/booking/form',
    name: 'BookingForm',
    component: () => import('../pages/booking/form.vue'),
    meta: { title: '填写预约' }
  },
  {
    path: '/order/list',
    name: 'OrderList',
    component: () => import('../pages/order/list.vue'),
    meta: { title: '我的订单' }
  },
  {
    path: '/member/index',
    name: 'MemberIndex',
    component: () => import('../pages/member/index.vue'),
    meta: { title: '会员中心' }
  },
  {
    path: '/user/index',
    name: 'UserIndex',
    component: () => import('../pages/user/index.vue'),
    meta: { title: '个人中心' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
