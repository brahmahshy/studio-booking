import { defineStore } from 'pinia'
import { authAPI, userAPI } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: uni.getStorageSync('token') || '',
    userInfo: null
  }),
  
  getters: {
    isLogin: state => !!state.token
  },
  
  actions: {
    async login(credentials) {
      const res = await authAPI.login(credentials)
      this.token = res.data.accessToken
      uni.setStorageSync('token', this.token)
      return res
    },
    
    async getUserInfo() {
      if (!this.token) return null
      try {
        const res = await userAPI.info()
        this.userInfo = res.data
        return res.data
      } catch (e) {
        this.logout()
        return null
      }
    },
    
    logout() {
      this.token = ''
      this.userInfo = null
      uni.removeStorageSync('token')
    }
  }
})
