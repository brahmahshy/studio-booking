<template>
  <view class="order-list-page">
    <!-- 标签筛选 -->
    <view class="tabs">
      <view 
        class="tab-item" 
        :class="{ active: currentTab === '' }"
        @click="changeTab('')"
      >全部</view>
      <view 
        class="tab-item" 
        :class="{ active: currentTab === 0 }"
        @click="changeTab(0)"
      >待支付</view>
      <view 
        class="tab-item" 
        :class="{ active: currentTab === 1 }"
        @click="changeTab(1)"
      >待审核</view>
      <view 
        class="tab-item" 
        :class="{ active: currentTab === 3 }"
        @click="changeTab(3)"
      >已完成</view>
    </view>

    <!-- 订单列表 -->
    <view class="order-list">
      <view class="order-item" v-for="item in list" :key="item.id">
        <view class="order-header">
          <text class="order-no">订单号: {{ item.id }}</text>
          <text class="order-status">{{ statusText(item.paymentStatus) }}</text>
        </view>
        <view class="order-content">
          <view class="order-info">
            <view class="studio-name">场景预约</view>
            <view class="order-date">{{ item.createdAt }}</view>
          </view>
          <view class="order-price">¥{{ item.amount }}</view>
        </view>
        <view class="order-actions">
          <view class="action-btn primary" v-if="item.paymentStatus === 0" @click="goToPay(item.id)">
            去支付
          </view>
          <view class="action-btn" @click="goToDetail(item.id)">
            查看详情
          </view>
        </view>
      </view>
    </view>

    <!-- 空状态 -->
    <view class="empty" v-if="list.length === 0">
      <text class="empty-icon">📭</text>
      <text class="empty-text">暂无订单</text>
    </view>
  </view>
</template>

<script>
import { orderAPI } from '../../api'

export default {
  data() {
    return {
      currentTab: '',
      list: [],
      pageNum: 1,
      pageSize: 10
    }
  },
  
  onLoad() {
    this.getList()
  },
  
  onReachBottom() {
    this.pageNum++
    this.getList()
  },
  
  methods: {
    async getList() {
      try {
        const params = { pageNum: this.pageNum, pageSize: this.pageSize }
        if (this.currentTab !== '') {
          params.paymentStatus = this.currentTab
        }
        const res = await orderAPI.list(params)
        if (this.pageNum === 1) {
          this.list = res.data.records || []
        } else {
          this.list = [...this.list, ...(res.data.records || [])]
        }
      } catch (e) {
        console.error(e)
      }
    },
    
    changeTab(tab) {
      this.currentTab = tab
      this.pageNum = 1
      this.getList()
    },
    
    statusText(status) {
      const texts = ['待支付', '已支付', '已退款']
      return texts[status] || '未知'
    },
    
    goToPay(id) {
      uni.navigateTo({ url: `/pages/order/pay?id=${id}` })
    },
    
    goToDetail(id) {
      uni.navigateTo({ url: `/pages/order/detail?id=${id}` })
    }
  }
}
</script>

<style lang="scss" scoped>
.order-list-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.tabs {
  display: flex;
  background: #fff;
  padding: 20rpx;
  
  .tab-item {
    flex: 1;
    text-align: center;
    padding: 15rpx 0;
    font-size: 28rpx;
    color: #666;
    position: relative;
    
    &.active {
      color: #ff6b35;
      font-weight: bold;
      
      &::after {
        content: '';
        position: absolute;
        bottom: 0;
        left: 50%;
        transform: translateX(-50%);
        width: 40rpx;
        height: 4rpx;
        background: #ff6b35;
        border-radius: 2rpx;
      }
    }
  }
}

.order-list {
  padding: 20rpx;
  
  .order-item {
    background: #fff;
    border-radius: 16rpx;
    padding: 25rpx;
    margin-bottom: 20rpx;
    
    .order-header {
      display: flex;
      justify-content: space-between;
      padding-bottom: 20rpx;
      border-bottom: 1rpx solid #f5f5f5;
      
      .order-no {
        font-size: 24rpx;
        color: #999;
      }
      
      .order-status {
        font-size: 26rpx;
        color: #ff6b35;
      }
    }
    
    .order-content {
      display: flex;
      justify-content: space-between;
      padding: 20rpx 0;
      
      .studio-name {
        font-size: 30rpx;
        font-weight: bold;
      }
      
      .order-date {
        font-size: 24rpx;
        color: #999;
        margin-top: 10rpx;
      }
      
      .order-price {
        font-size: 32rpx;
        color: #ff6b35;
        font-weight: bold;
      }
    }
    
    .order-actions {
      display: flex;
      justify-content: flex-end;
      gap: 20rpx;
      
      .action-btn {
        padding: 12rpx 30rpx;
        border: 1rpx solid #ddd;
        border-radius: 30rpx;
        font-size: 26rpx;
        color: #666;
        
        &.primary {
          background: #ff6b35;
          color: #fff;
          border: none;
        }
      }
    }
  }
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 100rpx 0;
  
  .empty-icon {
    font-size: 100rpx;
    margin-bottom: 20rpx;
  }
  
  .empty-text {
    font-size: 28rpx;
    color: #999;
  }
}
</style>
