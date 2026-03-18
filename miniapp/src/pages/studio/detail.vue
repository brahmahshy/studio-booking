<template>
  <view class="studio-detail-page">
    <!-- 图片轮播 -->
    <swiper class="images" indicator-dots circular v-if="detail.images && detail.images.length">
      <swiper-item v-for="(img, index) in detail.images" :key="index">
        <image :src="img" mode="aspectFill" />
      </swiper-item>
    </swiper>
    
    <!-- 基本信息 -->
    <view class="info-section">
      <view class="name">{{ detail.name }}</view>
      <view class="rating">⭐ {{ detail.rating || 4.8 }} ({{ detail.reviewCount || 0 }}人评价)</view>
      
      <view class="price-row">
        <text class="price">¥{{ detail.priceHour }}/小时</text>
        <text class="day-price" v-if="detail.priceDay">¥{{ detail.priceDay }}/天</text>
      </view>
    </view>
    
    <!-- 详细信息 -->
    <view class="info-section">
      <view class="info-item">
        <text class="label">📍 地址</text>
        <text class="value">{{ detail.address || '待完善' }}</text>
      </view>
      <view class="info-item">
        <text class="label">👥 容纳人数</text>
        <text class="value">{{ detail.capacity }}人</text>
      </view>
      <view class="info-item">
        <text class="label">⏰ 营业时间</text>
        <text class="value">{{ detail.openTime || '09:00-22:00' }}</text>
      </view>
    </view>
    
    <!-- 设备列表 -->
    <view class="info-section" v-if="detail.equipment && detail.equipment.length">
      <view class="section-title">📷 可用设备</view>
      <view class="equipment-list">
        <text class="equipment-tag" v-for="(eq, index) in detail.equipment" :key="index">{{ eq }}</text>
      </view>
    </view>
    
    <!-- 描述 -->
    <view class="info-section" v-if="detail.description">
      <view class="section-title">📝 简介</view>
      <view class="description">{{ detail.description }}</view>
    </view>
    
    <!-- 底部按钮 -->
    <view class="bottom-bar">
      <view class="action-btn collect" @click="handleCollect">
        <text>{{ collected ? '❤️' : '🤍' }}</text>
      </view>
      <view class="action-btn share" @click="handleShare">
        <text>📤</text>
      </view>
      <view class="book-btn" @click="goToBooking">立即预约</view>
    </view>
  </view>
</template>

<script>
import { studioAPI } from '../../api'

export default {
  data() {
    return {
      id: null,
      detail: {},
      collected: false
    }
  },
  
  onLoad(options) {
    this.id = options.id
    this.getDetail()
  },
  
  methods: {
    async getDetail() {
      try {
        const res = await studioAPI.detail(this.id)
        this.detail = res.data
      } catch (e) {
        console.error(e)
      }
    },
    
    handleCollect() {
      this.collected = !this.collected
      uni.showToast({
        title: this.collected ? '收藏成功' : '取消收藏',
        icon: 'none'
      })
    },
    
    handleShare() {
      uni.showToast({
        title: '分享功能开发中',
        icon: 'none'
      })
    },
    
    goToBooking() {
      uni.navigateTo({
        url: `/pages/booking/form?studioId=${this.id}`
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.studio-detail-page {
  padding-bottom: 120rpx;
  background: #f5f5f5;
}

.images {
  height: 500rpx;
  
  image {
    width: 100%;
    height: 100%;
  }
}

.info-section {
  background: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
  
  .name {
    font-size: 36rpx;
    font-weight: bold;
    margin-bottom: 10rpx;
  }
  
  .rating {
    font-size: 24rpx;
    color: #666;
    margin-bottom: 20rpx;
  }
  
  .price-row {
    .price {
      font-size: 36rpx;
      color: #ff6b35;
      font-weight: bold;
      margin-right: 20rpx;
    }
    
    .day-price {
      font-size: 24rpx;
      color: #999;
    }
  }
  
  .info-item {
    display: flex;
    justify-content: space-between;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f5f5f5;
    
    &:last-child {
      border-bottom: none;
    }
    
    .label {
      color: #666;
    }
    
    .value {
      color: #333;
    }
  }
  
  .section-title {
    font-size: 30rpx;
    font-weight: bold;
    margin-bottom: 20rpx;
  }
  
  .equipment-list {
    display: flex;
    flex-wrap: wrap;
    gap: 15rpx;
    
    .equipment-tag {
      padding: 10rpx 20rpx;
      background: #f5f5f5;
      border-radius: 8rpx;
      font-size: 24rpx;
    }
  }
  
  .description {
    font-size: 26rpx;
    color: #666;
    line-height: 1.6;
  }
}

.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  height: 110rpx;
  padding: 0 30rpx;
  background: #fff;
  box-shadow: 0 -2rpx 10rpx rgba(0,0,0,0.1);
  
  .action-btn {
    width: 80rpx;
    text-align: center;
    font-size: 40rpx;
  }
  
  .book-btn {
    flex: 1;
    height: 80rpx;
    line-height: 80rpx;
    text-align: center;
    background: #ff6b35;
    color: #fff;
    border-radius: 40rpx;
    font-size: 30rpx;
    margin-left: 30rpx;
  }
}
</style>
