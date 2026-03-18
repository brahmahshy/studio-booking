<template>
  <view class="login-page">
    <view class="logo">
      <text class="logo-icon">📸</text>
      <text class="logo-text">零点摄影棚</text>
    </view>

    <view class="login-form">
      <view class="form-item">
        <text class="icon">📱</text>
        <input class="input" v-model="form.phone" placeholder="请输入手机号" type="number" maxlength="11" />
      </view>
      
      <view class="form-item">
        <text class="icon">🔒</text>
        <input class="input" v-model="form.password" placeholder="请输入密码" password />
      </view>
    </view>

    <view class="login-btn" @click="handleLogin">登录</view>
    
    <view class="register-link">
      <text @click="goToRegister">还没有账号？立即注册</text>
    </view>
  </view>
</template>

<script>
import { useUserStore } from '../../store/user'

export default {
  data() {
    return {
      form: {
        phone: '',
        password: ''
      }
    }
  },
  
  methods: {
    async handleLogin() {
      if (!this.form.phone) {
        return uni.showToast({ title: '请输入手机号', icon: 'none' })
      }
      if (!this.form.password) {
        return uni.showToast({ title: '请输入密码', icon: 'none' })
      }
      
      try {
        const userStore = useUserStore()
        await userStore.login({
          account: this.form.phone,
          password: this.form.password
        })
        
        uni.showToast({ title: '登录成功' })
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      } catch (e) {
        console.error(e)
      }
    },
    
    goToRegister() {
      uni.navigateTo({ url: '/pages/user/register' })
    }
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  background: #fff;
  padding: 100rpx 60rpx;
}

.logo {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 80rpx;
  
  .logo-icon {
    font-size: 120rpx;
    margin-bottom: 20rpx;
  }
  
  .logo-text {
    font-size: 40rpx;
    font-weight: bold;
    color: #333;
  }
}

.login-form {
  .form-item {
    display: flex;
    align-items: center;
    height: 100rpx;
    border-bottom: 1rpx solid #eee;
    margin-bottom: 20rpx;
    
    .icon {
      font-size: 40rpx;
      margin-right: 20rpx;
    }
    
    .input {
      flex: 1;
      font-size: 30rpx;
    }
  }
}

.login-btn {
  height: 96rpx;
  line-height: 96rpx;
  text-align: center;
  background: #ff6b35;
  color: #fff;
  border-radius: 48rpx;
  font-size: 32rpx;
  margin-top: 60rpx;
}

.register-link {
  text-align: center;
  margin-top: 40rpx;
  
  text {
    color: #ff6b35;
    font-size: 28rpx;
  }
}
</style>
