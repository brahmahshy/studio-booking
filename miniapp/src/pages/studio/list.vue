<template>
  <view class="studio-list-page">
    <!-- 分类标签 -->
    <scroll-view class="category-scroll" scroll-x>
      <view 
        class="category-item" 
        :class="{ active: currentCategory === '' }"
        @click="changeCategory('')"
      >
        全部
      </view>
      <view 
        v-for="item in categories" 
        :key="item"
        class="category-item"
        :class="{ active: currentCategory === item }"
        @click="changeCategory(item)"
      >
        {{ item }}
      </view>
    </scroll-view>

    <!-- 场景列表 -->
    <view class="studio-list">
      <view 
        class="studio-card" 
        v-for="item in list" 
        :key="item.id"
        @click="goToDetail(item.id)"
      >
        <image class="studio-img" :src="item.images && item.images[0]" mode="aspectFill" />
        <view class="studio-info">
          <view class="studio-name">{{ item.name }}</view>
          <view class="studio-desc">{{ item.description }}</view>
          <view class="studio-meta">
            <text class="price">¥{{ item.priceHour }}/小时</text>
            <text class="capacity">容纳{{ item.capacity }}人</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 加载更多 -->
    <view class="load-more" v-if="list.length > 0">
      <text v-if="loading">加载中...</text>
      <text v-else-if="noMore">没有更多了</text>
    </view>
  </view>
</template>

<script>
import { studioAPI } from '../../api'

export default {
  data() {
    return {
      currentCategory: '',
      categories: ['室内', '室外', '主题', '绿幕'],
      list: [],
      pageNum: 1,
      pageSize: 10,
      loading: false,
      noMore: false
    }
  },
  
  onLoad() {
    this.getList()
  },
  
  onReachBottom() {
    if (!this.noMore) {
      this.pageNum++
      this.getList()
    }
  },
  
  methods: {
    async getList() {
      if (this.loading) return
      this.loading = true
      
      try {
        const res = await studioAPI.list({
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          category: this.currentCategory,
          status: true
        })
        
        const newList = res.data.records || []
        if (this.pageNum === 1) {
          this.list = newList
        } else {
          this.list = [...this.list, ...newList]
        }
        
        this.noMore = newList.length < this.pageSize
      } catch (e) {
        console.error(e)
      } finally {
        this.loading = false
      }
    },
    
    changeCategory(category) {
      this.currentCategory = category
      this.pageNum = 1
      this.noMore = false
      this.getList()
    },
    
    goToDetail(id) {
      uni.navigateTo({ url: `/pages/studio/detail?id=${id}` })
    }
  }
}
</script>

<style lang="scss" scoped>
.studio-list-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.category-scroll {
  white-space: nowrap;
  padding: 20rpx;
  background: #fff;
  
  .category-item {
    display: inline-block;
    padding: 12rpx 30rpx;
    margin-right: 20rpx;
    background: #f5f5f5;
    border-radius: 30rpx;
    font-size: 26rpx;
    
    &.active {
      background: #ff6b35;
      color: #fff;
    }
  }
}

.studio-list {
  padding: 20rpx;
  
  .studio-card {
    background: #fff;
    border-radius: 16rpx;
    overflow: hidden;
    margin-bottom: 20rpx;
    
    .studio-img {
      width: 100%;
      height: 360rpx;
    }
    
    .studio-info {
      padding: 20rpx;
      
      .studio-name {
        font-size: 30rpx;
        font-weight: bold;
        margin-bottom: 10rpx;
      }
      
      .studio-desc {
        font-size: 24rpx;
        color: #666;
        margin-bottom: 15rpx;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
      
      .studio-meta {
        display: flex;
        justify-content: space-between;
        font-size: 24rpx;
        
        .price {
          color: #ff6b35;
          font-weight: bold;
        }
        
        .capacity {
          color: #999;
        }
      }
    }
  }
}

.load-more {
  text-align: center;
  padding: 30rpx;
  color: #999;
  font-size: 24rpx;
}
</style>
