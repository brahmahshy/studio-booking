import axios from 'axios'

const request = axios.create({
  baseURL: 'http://localhost:8080/api/v1',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = uni.getStorageSync('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      uni.showToast({
        title: res.message || '请求失败',
        icon: 'none'
      })
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    uni.showToast({
      title: error.message || '网络错误',
      icon: 'none'
    })
    return Promise.reject(error)
  }
)

export default request

// 认证相关
export const authAPI = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  sendCode: (phone) => request.post('/auth/send-code', null, { params: { phone } })
}

// 场景相关
export const studioAPI = {
  list: (params) => request.get('/studios', { params }),
  detail: (id) => request.get(`/studios/${id}`)
}

// 预约相关
export const bookingAPI = {
  available: (params) => request.get('/bookings/available', { params }),
  create: (data) => request.post('/bookings', data),
  list: (params) => request.get('/bookings', { params }),
  cancel: (id) => request.put(`/bookings/${id}/cancel`)
}

// 订单相关
export const orderAPI = {
  create: (params) => request.post('/orders', null, { params }),
  list: (params) => request.get('/orders', { params }),
  detail: (id) => request.get(`/orders/${id}`),
  pay: (id, paymentMethod) => request.post(`/orders/${id}/pay`, null, { params: { paymentMethod } }),
  refund: (id) => request.post(`/orders/${id}/refund`)
}

// 会员相关
export const memberAPI = {
  cards: (params) => request.get('/member/cards', { params }),
  buy: (cardId) => request.post('/member/buy', null, { params: { cardId } }),
  recharge: (amount) => request.post('/member/recharge', null, { params: { amount } }),
  myCard: () => request.get('/member/my-card')
}

// 优惠券相关
export const couponAPI = {
  available: () => request.get('/coupons/available'),
  claim: (id) => request.post(`/coupons/${id}/claim`),
  myList: (params) => request.get('/coupons/my', { params })
}

// 分销相关
export const affiliateAPI = {
  stats: () => request.get('/affiliate/stats'),
  records: (params) => request.get('/affiliate/records', { params }),
  withdraw: (amount) => request.post('/affiliate/withdraw', null, { params: { amount } }),
  link: () => request.get('/affiliate/link')
}

// 用户相关
export const userAPI = {
  info: () => request.get('/users/me'),
  update: (data) => request.put('/users/me', data)
}
