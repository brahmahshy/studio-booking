<template>
  <view class="member-page">
    <!-- 会员卡片 -->
    <view class="member-card">
      <view class="card-info">
        <view class="nickname">{{ userInfo.nickname || '用户' }}</view>
        <view class="level">{{ memberLevelName }}</view>
      </view>
      <view class="card-stats">
        <view class="stat-item">
          <text class="value">¥{{ userInfo.balance || 0 }}</text>
          <text class="label">余额</text>
        </view>
        <view class="stat-item">
          <text class="value">{{ userInfo.points || 0 }}</text>
          <text class="label">积分</text>
        </view>
      </view>
    </view>

    <!-- 快捷操作 -->
    <view class="quick-actions">
      <view class="action-item" @click="goToRecharge">
        <text class="icon">💳</text>
        <text>充值</text>
      </view>
      <view class="action-item">
        <text class="icon">🎫</text>
        <text>优惠券</text>
      </view>
      <view class="action-item">
        <text class="icon">🎁</text>
        <text>积分</text>
      </view>
    </view>

    <!-- 会员卡列表 -->
    <view class="section">
      <view class="section-title">会员卡</view>
      <view class="card-list">
        <view class="member-card-item" v-for="card in memberCards" :key="card.id">
          <view class="card-name">{{ card.name }}</view>
          <view class="card-discount">{{ card.discount }}折</view>
          <view class="card-price">¥{{ card.price }}/年</view>
          <view class="buy-btn" @click="buyCard(card.id)">购买</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { memberAPI } from '../../api'
import { useUserStore } from '../../store/user'

export default {
  data() {
    return {
      memberCards: []
    }
  },
  
  computed: {
    userStore() {
      return useUserStore()
    },
    userInfo() {
      return this.userStore.userInfo || {}
    },
    memberLevelName() {
      const levels = ['普通会员', '银卡会员', '金卡会员', '黑卡会员']
      return levels[this.userInfo.memberLevel?.code || 0]
    }
  },
  
  async onShow() {
    await this.userStore.getUserInfo()
    this.getMemberCards()
  },
  
  methods: {
    async getMemberCards() {
      try {
        const res = await memberAPI.cards()
        this.memberCards = res.data.records || []
      } catch (e) {
        console.error(e)
      }
    },
    
    goToRecharge() {
      uni.navigateTo({ url: '/pages/member/recharge' })
    },
    
    async buyCard(cardId) {
      try {
        await memberAPI.buy(cardId)
        uni.showToast({ title: '购买成功' })
        await this.userStore.getUserInfo()
      } catch (e) {
        console.error(e)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.member-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.member-card {
  background: linear-gradient(135deg, #ff6b35, #ff8f5a);
  padding: 40rpx;
  margin: 20rpx;
  border-radius: 24rpx;
  color: #fff;
  
  .card-info {
    margin-bottom: 40rpx;
    
    .nickname {
      font-size: 36rpx;
      font-weight: bold;
      margin-bottom: 10rpx;
    }
    
    .level {
      font-size: 24rpx;
      opacity: 0.9;
    }
  }
  
  .card-stats {
    display: flex;
    
    .stat-item {
      flex: 1;
      
      .value {
        font-size: 40rpx;
        font-weight: bold;
        display: block;
        margin-bottom: 10rpx;
      }
      
      .label {
        font-size: 24rpx;
        opacity: 0.8;
      }
    }
  }
}

.quick-actions {
  display: flex;
  background: #fff;
  padding: 30rpx;
  margin: 20rpx;
  border-radius: 16rpx;
  
  .action-item {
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

.section {
  padding: 20rpx 30rpx;
  
  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    margin-bottom: 20rpx;
  }
}

.card-list {
  .member-card-item {
    background: #fff;
    border-radius: 16rpx;
    padding: 30rpx;
    margin-bottom: 20rpx;
    display: flex;
    align-items: center;
    
    .card-name {
      flex: 1;
      font-size: 30rpx;
      font-weight: bold;
    }
    
    .card-discount {
      color: #ff6b35;
      margin-right: 20rpx;
    }
    
    .card-price {
      color: #999;
      margin-right: 20rpx;
    }
    
    .buy-btn {
      padding: 15rpx 40rpx;
      background: #ff6b35;
      color: #fff;
      border-radius: 30rpx;
      font-size: 26rpx;
    }
  }
}
</style>
