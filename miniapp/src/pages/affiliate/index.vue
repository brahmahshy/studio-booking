<template>
  <view class="affiliate-page">
    <!-- 统计卡片 -->
    <view class="stats-card">
      <view class="stats-title">本月预估收入</view>
      <view class="stats-amount">¥{{ stats.availableCommission || 0 }}</view>
      <view class="stats-change" v-if="stats.totalCommission > 0">
        累计收入 ¥{{ stats.totalCommission }}
      </view>
    </view>

    <!-- 推广数据 -->
    <view class="data-section">
      <view class="data-item">
        <text class="value">{{ stats.totalUsers || 0 }}</text>
        <text class="label">累计推广</text>
      </view>
      <view class="data-item">
        <text class="value">{{ stats.totalOrders || 0 }}</text>
        <text class="label">订单数</text>
      </view>
      <view class="data-item">
        <text class="value">¥{{ stats.totalCommission || 0 }}</text>
        <text class="label">累计佣金</text>
      </view>
    </view>

    <!-- 推广方式 -->
    <view class="action-section">
      <view class="section-title">推广方式</view>
      <view class="action-buttons">
        <view class="action-btn" @click="generatePoster">
          <text class="icon">🖼️</text>
          <text>生成海报</text>
        </view>
        <view class="action-btn" @click="copyLink">
          <text class="icon">🔗</text>
          <text>复制链接</text>
        </view>
      </view>
      <view class="invite-code">
        <text>我的邀请码：</text>
        <text class="code">{{ inviteCode }}</text>
      </view>
    </view>

    <!-- 佣金明细 -->
    <view class="records-section">
      <view class="section-title">佣金明细</view>
      <view class="records-list">
        <view class="record-item" v-for="item in records" :key="item.id">
          <view class="record-info">
            <text class="record-title">订单 #{{ item.orderId }}</text>
            <text class="record-date">{{ item.createdAt }}</text>
          </view>
          <text class="record-amount">+¥{{ item.commission }}</text>
        </view>
        <view class="empty" v-if="records.length === 0">
         暂无记录
        </view>
      </view>
    </view>

    <!-- 提现按钮 -->
    <view class="withdraw-btn" @click="handleWithdraw" v-if="stats.availableCommission > 0">
      立即提现
    </view>
  </view>
</template>

<script>
import { affiliateAPI } from '../../api'

export default {
  data() {
    return {
      stats: {},
      records: [],
      inviteCode: ''
    }
  },
  
  onShow() {
    this.getStats()
    this.getRecords()
    this.getLink()
  },
  
  methods: {
    async getStats() {
      try {
        const res = await affiliateAPI.stats()
        this.stats = res.data
      } catch (e) {
        console.error(e)
      }
    },
    
    async getRecords() {
      try {
        const res = await affiliateAPI.records({ pageNum: 1, pageSize: 10 })
        this.records = res.data.records || []
      } catch (e) {
        console.error(e)
      }
    },
    
    async getLink() {
      try {
        const res = await affiliateAPI.link()
        this.inviteCode = res.data
      } catch (e) {
        console.error(e)
      }
    },
    
    generatePoster() {
      uni.showToast({ title: '海报生成中...', icon: 'none' })
    },
    
    copyLink() {
      uni.setClipboardData({
        data: `零点摄影棚 ${this.inviteCode}`,
        success: () => {
          uni.showToast({ title: '邀请码已复制' })
        }
      })
    },
    
    handleWithdraw() {
      uni.showModal({
        title: '提现',
        content: `确认提现 ¥${this.stats.availableCommission}？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              await affiliateAPI.withdraw(this.stats.availableCommission)
              uni.showToast({ title: '提现申请已提交' })
              this.getStats()
            } catch (e) {
              console.error(e)
            }
          }
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.affiliate-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 150rpx;
}

.stats-card {
  background: linear-gradient(135deg, #1e3a5f, #2d5a87);
  padding: 60rpx 40rpx;
  color: #fff;
  text-align: center;
  
  .stats-title {
    font-size: 28rpx;
    opacity: 0.9;
  }
  
  .stats-amount {
    font-size: 72rpx;
    font-weight: bold;
    margin: 20rpx 0;
  }
  
  .stats-change {
    font-size: 24rpx;
    opacity: 0.8;
  }
}

.data-section {
  display: flex;
  background: #fff;
  padding: 40rpx 0;
  margin-bottom: 20rpx;
  
  .data-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    
    .value {
      font-size: 40rpx;
      font-weight: bold;
      color: #333;
      margin-bottom: 10rpx;
    }
    
    .label {
      font-size: 24rpx;
      color: #999;
    }
  }
}

.action-section {
  background: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
  
  .section-title {
    font-size: 30rpx;
    font-weight: bold;
    margin-bottom: 30rpx;
  }
  
  .action-buttons {
    display: flex;
    gap: 30rpx;
    margin-bottom: 30rpx;
    
    .action-btn {
      flex: 1;
      height: 160rpx;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      background: #f5f5f5;
      border-radius: 16rpx;
      
      .icon {
        font-size: 60rpx;
        margin-bottom: 15rpx;
      }
      
      text {
        font-size: 26rpx;
        color: #666;
      }
    }
  }
  
  .invite-code {
    text-align: center;
    font-size: 26rpx;
    color: #666;
    
    .code {
      color: #ff6b35;
      font-weight: bold;
    }
  }
}

.records-section {
  background: #fff;
  padding: 30rpx;
  
  .section-title {
    font-size: 30rpx;
    font-weight: bold;
    margin-bottom: 20rpx;
  }
  
  .records-list {
    .record-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 25rpx 0;
      border-bottom: 1rpx solid #f5f5f5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .record-info {
        .record-title {
          font-size: 28rpx;
          color: #333;
          display: block;
        }
        
        .record-date {
          font-size: 24rpx;
          color: #999;
          margin-top: 8rpx;
        }
      }
      
      .record-amount {
        font-size: 32rpx;
        color: #ff6b35;
        font-weight: bold;
      }
    }
    
    .empty {
      text-align: center;
      padding: 60rpx;
      color: #999;
    }
  }
}

.withdraw-btn {
  position: fixed;
  bottom: 40rpx;
  left: 30rpx;
  right: 30rpx;
  height: 96rpx;
  line-height: 96rpx;
  text-align: center;
  background: #ff6b35;
  color: #fff;
  border-radius: 48rpx;
  font-size: 32rpx;
}
</style>
