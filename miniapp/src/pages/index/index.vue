<template>
  <view class="index-page">
    <!-- 顶部搜索 -->
    <view class="search-bar">
      <view class="search-input" @click="goToStudioList">
        <text class="icon">🔍</text>
        <text>搜索场景...</text>
      </view>
    </view>

    <!-- 轮播图 -->
    <swiper class="banner" indicator-dots autoplay circular>
      <swiper-item v-for="(item, index) in banners" :key="index">
        <image :src="item.image" mode="aspectFill" />
      </swiper-item>
    </swiper>

    <!-- 快捷入口 -->
    <view class="quick-entry">
      <view class="entry-item" @click="goToStudioList">
        <view class="entry-icon">📷</view>
        <text>场景</text>
      </view>
      <view class="entry-item" @click="goToCalendar">
        <view class="entry-icon">📅</view>
        <text>预约</text>
      </view>
      <view class="entry-item" @click="goToMember">
        <view class="entry-icon">👑</view>
        <text>会员</text>
      </view>
      <view class="entry-item" @click="goToAffiliate">
        <view class="entry-icon">💰</view>
        <text>分销</text>
      </view>
    </view>

    <!-- 为你推荐 -->
    <view class="section">
      <view class="section-title">为你推荐</view>
      <view class="studio-list">
        <view 
          class="studio-card" 
          v-for="item in recommendList" 
          :key="item.id"
          @click="goToDetail(item.id)"
        >
          <image class="studio-img" :src="item.images && item.images[0]" mode="aspectFill" />
          <view class="studio-info">
            <view class="studio-name">{{ item.name }}</view>
            <view class="studio-meta">
              <text class="price">¥{{ item.priceHour }}/小时</text>
              <text class="rating">⭐ {{ item.rating || 4.8 }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 公告 -->
    <view class="notice" v-if="notice">
      <text class="notice-icon">📢</text>
      <text class="notice-text">{{ notice }}</text>
    </view>
  </view>
</template>

<script>
import { studioAPI } from '../../api'

export default {
  data() {
    return {
      banners: [
        { image: 'https://picsum.photos/750/300?random=1' },
        { image: 'https://picsum.photos/750/300?random=2' }
      ],
      recommendList: [],
      notice: '春节期间正常营业，欢迎预约！'
    }
  },
  
  onLoad() {
    this.getRecommendList()
  },
  
  methods: {
    async getRecommendList() {
      try {
        const res = await studioAPI.list({ pageNum: 1, pageSize: 6, status: true })
        this.recommendList = res.data.records || []
      } catch (e) {
        console.error(e)
      }
    },
    
    goToStudioList() {
      uni.navigateTo({ url: '/pages/studio/list' })
    },
    
    goToCalendar() {
      uni.navigateTo({ url: '/pages/booking/calendar' })
    },
    
    goToMember() {
      uni.navigateTo({ url: '/pages/member/index' })
    },
    
    goToAffiliate() {
      uni.navigateTo({ url: '/pages/affiliate/index' })
    },
    
    goToDetail(id) {
      uni.navigateTo({ url: `/pages/studio/detail?id=${id}` })
    }
  }
}
</script>

<style lang="scss" scoped>
.index-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.search-bar {
  padding: 20rpx 30rpx;
  background: #fff;
  
  .search-input {
    display: flex;
    align-items: center;
    height: 72rpx;
    background: #f5f5f5;
    border-radius: 36rpx;
    padding: 0 30rpx;
    color: #999;
    
    .icon {
      margin-right: 10rpx;
    }
  }
}

.banner {
  height: 300rpx;
  
  image {
    width: 100%;
    height: 100%;
  }
}

.quick-entry {
  display: flex;
  justify-content: space-around;
  padding: 40rpx 0;
  background: #fff;
  margin-bottom: 20rpx;
  
  .entry-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    
    .entry-icon {
      width: 100rpx;
      height: 100rpx;
      background: #FFF5E6;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 50rpx;
      margin-bottom: 10rpx;
    }
    
    text {
      font-size: 24rpx;
      color: #333;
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

.studio-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;
  
  .studio-card {
    background: #fff;
    border-radius: 16rpx;
    overflow: hidden;
    
    .studio-img {
      width: 100%;
      height: 240rpx;
    }
    
    .studio-info {
      padding: 20rpx;
      
      .studio-name {
        font-size: 28rpx;
        font-weight: bold;
        margin-bottom: 10rpx;
      }
      
      .studio-meta {
        display: flex;
        justify-content: space-between;
        font-size: 24rpx;
        
        .price {
          color: #ff6b35;
        }
        
        .rating {
          color: #666;
        }
      }
    }
  }
}

.notice {
  display: flex;
  align-items: center;
  padding: 20rpx 30rpx;
  margin: 20rpx;
  background: #fff;
  border-radius: 12rpx;
  
  .notice-icon {
    margin-right: 10rpx;
  }
  
  .notice-text {
    font-size: 24rpx;
    color: #666;
  }
}
</style>
