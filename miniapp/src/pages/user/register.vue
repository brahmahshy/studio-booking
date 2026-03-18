<template>
  <view class="register-page">
    <view class="title">注册账号</view>

    <view class="form">
      <view class="form-item">
        <text class="icon">📱</text>
        <input class="input" v-model="form.phone" placeholder="请输入手机号" type="number" maxlength="11" />
      </view>
      
      <view class="form-item">
        <text class="icon">🔒</text>
        <input class="input" v-model="form.password" placeholder="请输入密码" password />
      </view>
      
      <view class="form-item">
        <text class="icon">🔒</text>
        <input class="input" v-model="form.confirmPassword" placeholder="请确认密码" password />
      </view>
      
      <view class="form-item">
        <text class="icon">🔢</text>
        <input class="input" v-model="form.code" placeholder="请输入验证码" type="number" />
        <view class="send-code" @click="sendCode" :class="{ disabled: counting }">
          {{ counting ? `${countdown}s` : '发送验证码' }}
        </view>
      </view>
      
      <view class="form-item">
        <text class="icon">💡</text>
        <input class="input" v-model="form.referralCode" placeholder="请输入邀请码（选填）" />
      </view>
    </view>

    <view class="register-btn" @click="handleRegister">注册</view>
    
    <view class="login-link">
      <text @click="goToLogin">已有账号？立即登录</text>
    </view>
  </view>
</template>

<script>
import { authAPI } from '../../api'

export default {
  data() {
    return {
      form: {
        phone: '',
        password: '',
        confirmPassword: '',
        code: '',
        referralCode: ''
      },
      counting: false,
      countdown: 60
    }
  },
  
  methods: {
    async sendCode() {
      if (this.counting) return
      if (!this.form.phone || this.form.phone.length !== 11) {
        return uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
      }
      
      try {
        await authAPI.sendCode(this.form.phone)
        uni.showToast({ title: '验证码已发送' })
        
        this.counting = true
        this.countdown = 60
        const timer = setInterval(() => {
          this.countdown--
          if (this.countdown <= 0) {
            clearInterval(timer)
            this.counting = false
          }
        }, 1000)
      } catch (e) {
        console.error(e)
      }
    },
    
    async handleRegister() {
      if (!this.form.phone) {
        return uni.showToast({ title: '请输入手机号', icon: 'none' })
      }
      if (!this.form.password) {
        return uni.showToast({ title: '请输入密码', icon: 'none' })
      }
      if (this.form.password !== this.form.confirmPassword) {
        return uni.showToast({ title: '两次密码不一致', icon: 'none' })
      }
      if (!this.form.code) {
        return uni.showToast({ title: '请输入验证码', icon: 'none' })
      }
      
      try {
        await authAPI.register(this.form)
        uni.showToast({ title: '注册成功' })
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      } catch (e) {
        console.error(e)
      }
    },
    
    goToLogin() {
      uni.navigateBack()
    }
  }
}
</script>

<style lang="scss" scoped>
.register-page {
  min-height: 100vh;
  background: #fff;
  padding: 60rpx;
}

.title {
  font-size: 48rpx;
  font-weight: bold;
  margin-bottom: 60rpx;
}

.form {
  .form-item {
    display: flex;
    align-items: center;
    height: 100rpx;
    border-bottom: 1rpx solid #eee;
    margin-bottom: 10rpx;
    
    .icon {
      font-size: 40rpx;
      margin-right: 20rpx;
    }
    
    .input {
      flex: 1;
      font-size: 30rpx;
    }
    
    .send-code {
      color: #ff6b35;
      font-size: 26rpx;
      padding: 10rpx 20rpx;
      
      &.disabled {
        color: #999;
      }
    }
  }
}

.register-btn {
  height: 96rpx;
  line-height: 96rpx;
  text-align: center;
  background: #ff6b35;
  color: #fff;
  border-radius: 48rpx;
  font-size: 32rpx;
  margin-top: 60rpx;
}

.login-link {
  text-align: center;
  margin-top: 40rpx;
  
  text {
    color: #ff6b35;
    font-size: 28rpx;
  }
}
</style>
