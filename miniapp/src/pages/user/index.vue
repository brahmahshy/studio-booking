<template>
  <view class="user-page">
    <!-- 用户信息 -->
    <view class="user-header" @click="goToLogin">
      <image class="avatar" :src="userInfo.avatar || '/static/default-avatar.png'" />
      <view class="info">
        <view class="nickname">{{ userInfo.nickname || '点击登录' }}</view>
        <view class="phone">{{ userInfo.phone || '' }}</view>
      </view>
      <text class="arrow">›</text>
    </view>

    <!-- 订单快捷入口 -->
    <view class="order-quick">
      <view class="quick-item" @click="goToOrderList(0)">
        <text class="icon">💳</text>
        <text>待支付</text>
      </view>
      <view class="quick-item" @click="goToOrderList(1)">
        <text class="icon">📋</text>
        <text>待审核</text>
      </view>
      <view class="quick-item" @click="goToOrderList(3)">
        <text class="icon">✅</text>
        <text>已完成</text>
      </view>
    </view>

    <!-- 菜单列表 -->
    <view class="menu-list">
      <view class="menu-item" @click="goToMyBookings">
        <text class="icon">📅</text>
        <text class="label">我的预约</text>
        <text class="arrow">›</text>
      </view>
      <view class="menu-item">
        <text class="icon">❤️</text>
        <text class="label">我的收藏</text>
        <text class="arrow">›</text>
      </view>
      <view class="menu-item">
        <text class="icon">🎫</text>
        <text class="label">优惠券</text>
        <text class="arrow">›</text>
      </view>
      <view class="menu-item" @click="goToAffiliate">
        <text class="icon">💰</text>
        <text class="label">分销中心</text>
        <text class="arrow">›</text>
      </view>
      <view class="menu-item">
        <text class="icon">👤</text>
        <text class="label">实名认证</text>
        <text class="arrow">›</text>
      </view>
    </view>

    <view class="menu-list">
      <view class="menu-item">
        <text class="icon">❓</text>
        <text class="label">常见问题</text>
        <text class="arrow">›</text>
      </view>
      <view class="menu-item">
        <text class="icon">📞</text>
        <text class="label">联系客服</text>
        <text class="arrow">›</text>
      </view>
      <view class="menu-item">
        <text class="icon">⚙️</text>
        <text class="label">设置</text>
        <text class="arrow">›</text>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-btn" v-if="userStore.isLogin" @click="handleLogout">
      退出登录
    </view>
  </view>
</template>

<script>
import { useUserStore } from '../../store/user'

export default {
  data() {
    return {}
  },
  
  computed: {
    userStore() {
      return useUserStore()
    },
    userInfo() {
      return this.userStore.userInfo || {}
    }
  },
  
  onShow() {
    if (this.userStore.isLogin) {
      this.userStore.getUserInfo()
    }
  },
  
  methods: {
    goToLogin() {
      if (!this.userStore.isLogin) {
        uni.navigateTo({ url: '/pages/user/login' })
      }
    },
    
    goToOrderList(status) {
      uni.navigateTo({ url: `/pages/order/list?status=${status}` })
    },
    
    goToMyBookings() {
      uni.navigateTo({ url: '/pages/booking/my' })
    },
    
    goToAffiliate() {
      uni.navigateTo({ url: '/pages/affiliate/index' })
    },
    
    handleLogout() {
      uni.showModal({
        title: '提示',
        content: '确定要退出登录吗？',
        success: (res) => {
          if (res.confirm) {
            this.userStore.logout()
            uni.showToast({ title: '已退出' })
          }
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.user-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.user-header {
  display: flex;
  align-items: center;
  padding: 40rpx 30rpx;
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  color: #fff;
  
  .avatar {
    width: 120rpx;
    height: 120rpx;
    border-radius: 60rpx;
    background: #ddd;
  }
  
  .info {
    flex: 1;
    margin-left: 30rpx;
    
    .nickname {
      font-size: 36rpx;
      font-weight: bold;
    }
    
    .phone {
      font-size: 26rpx;
      opacity: 0.8;
      margin-top: 10rpx;
    }
  }
  
  .arrow {
    font-size: 40rpx;
    opacity: 0.6;
  }
}

.order-quick {
  display: flex;
  background: #fff;
  padding: 30rpx 0;
  margin-bottom: 20rpx;
  
  .quick-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    
    .icon {
      font-size: 48rpx;
      margin-bottom: 10rpx;
    }
    
    text {
      font-size: 24rpx;
      color: #666;
    }
  }
}

.menu-list {
  background: #fff;
  margin-bottom: 20rpx;
  
  .menu-item {
    display: flex;
    align-items: center;
    padding: 30rpx;
    border-bottom: 1rpx solid #f5f5f5;
    
    &:last-child {
      border-bottom: none;
    }
    
    .icon {
      font-size: 40rpx;
      margin-right: 20rpx;
    }
    
    .label {
      flex: 1;
      font-size: 28rpx;
    }
    
    .arrow {
      color: #ccc;
      font-size: 32rpx;
    }
  }
}

.logout-btn {
  margin: 40rpx 30rpx;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  background: #fff;
  border-radius: 44rpx;
  font-size: 30rpx;
  color: #666;
}
</style>
