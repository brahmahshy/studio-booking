<template>
  <view class="booking-form-page">
    <!-- 预约信息 -->
    <view class="section">
      <view class="section-title">预约信息</view>
      <view class="form-item">
        <text class="label">选择日期</text>
        <picker mode="date" :value="form.date" :min-date="minDate" @change="onDateChange">
          <view class="picker-value">
            {{ form.date || '请选择日期' }}
          </view>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="label">开始时间</text>
        <picker mode="time" :value="form.timeStart" @change="onStartTimeChange">
          <view class="picker-value">
            {{ form.timeStart || '请选择时间' }}
          </view>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="label">结束时间</text>
        <picker mode="time" :value="form.timeEnd" @change="onEndTimeChange">
          <view class="picker-value">
            {{ form.timeEnd || '请选择时间' }}
          </view>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="label">拍摄类型</text>
        <picker :range="typeOptions" @change="onTypeChange">
          <view class="picker-value">
            {{ form.type || '请选择类型' }}
          </view>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="label">拍摄人数</text>
        <view class="stepper">
          <text class="btn minus" @click="decreaseCount">-</text>
          <text class="count">{{ form.peopleCount }}</text>
          <text class="btn plus" @click="increaseCount">+</text>
        </view>
      </view>
      
      <view class="form-item">
        <text class="label">备注</text>
        <textarea 
          class="remark-input" 
          v-model="form.remark" 
          placeholder="请输入特殊需求..." 
          maxlength="200"
        />
      </view>
    </view>
    
    <!-- 费用明细 -->
    <view class="section">
      <view class="section-title">费用明细</view>
      <view class="fee-row">
        <text>场地费</text>
        <text>¥{{ totalPrice }}</text>
      </view>
      <view class="fee-row" v-if="discount > 0">
        <text>优惠券</text>
        <text class="discount">-¥{{ discount }}</text>
      </view>
      <view class="fee-row total">
        <text>合计</text>
        <text class="total-price">¥{{ finalPrice }}</text>
      </view>
    </view>
    
    <!-- 底部按钮 -->
    <view class="bottom-bar">
      <view class="pay-btn" @click="handleSubmit">确认支付 ¥{{ finalPrice }}</view>
    </view>
  </view>
</template>

<script>
import { bookingAPI, studioAPI } from '../../api'

export default {
  data() {
    return {
      studioId: null,
      studioInfo: null,
      form: {
        date: '',
        timeStart: '',
        timeEnd: '',
        type: '',
        peopleCount: 1,
        remark: ''
      },
      typeOptions: ['人像', '婚纱', '写真', '商品', '视频', '其他'],
      minDate: new Date().toISOString().split('T')[0],
      pricePerHour: 0,
      discount: 0
    }
  },
  
  computed: {
    hours() {
      if (!this.form.timeStart || !this.form.timeEnd) return 0
      const start = parseInt(this.form.timeStart.split(':')[0])
      const end = parseInt(this.form.timeEnd.split(':')[0])
      return Math.max(0, end - start)
    },
    
    totalPrice() {
      return this.pricePerHour * this.hours
    },
    
    finalPrice() {
      return Math.max(0, this.totalPrice - this.discount)
    }
  },
  
  onLoad(options) {
    this.studioId = options.studioId
    if (this.studioId) {
      this.getStudioInfo()
    }
  },
  
  methods: {
    async getStudioInfo() {
      try {
        const res = await studioAPI.detail(this.studioId)
        this.studioInfo = res.data
        this.pricePerHour = res.data.priceHour || 0
      } catch (e) {
        console.error(e)
      }
    },
    
    onDateChange(e) {
      this.form.date = e.detail.value
    },
    
    onStartTimeChange(e) {
      this.form.timeStart = e.detail.value
    },
    
    onEndTimeChange(e) {
      this.form.timeEnd = e.detail.value
    },
    
    onTypeChange(e) {
      this.form.type = this.typeOptions[e.detail.value]
    },
    
    decreaseCount() {
      if (this.form.peopleCount > 1) {
        this.form.peopleCount--
      }
    },
    
    increaseCount() {
      this.form.peopleCount++
    },
    
    async handleSubmit() {
      if (!this.form.date) {
        return uni.showToast({ title: '请选择日期', icon: 'none' })
      }
      if (!this.form.timeStart || !this.form.timeEnd) {
        return uni.showToast({ title: '请选择时间', icon: 'none' })
      }
      if (this.hours <= 0) {
        return uni.showToast({ title: '结束时间必须大于开始时间', icon: 'none' })
      }
      
      try {
        // 创建预约
        const bookingRes = await bookingAPI.create({
          studioId: this.studioId,
          bookingDate: this.form.date,
          timeStart: this.form.timeStart,
          timeEnd: this.form.timeEnd,
          type: this.form.type,
          peopleCount: this.form.peopleCount,
          remark: this.form.remark
        })
        
        // 创建订单
        await orderAPI.create({
          bookingId: bookingRes.data.id
        })
        
        uni.showToast({ title: '预约成功' })
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      } catch (e) {
        console.error(e)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.booking-form-page {
  padding: 20rpx;
  padding-bottom: 150rpx;
  background: #f5f5f5;
}

.section {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  
  .section-title {
    font-size: 30rpx;
    font-weight: bold;
    margin-bottom: 20rpx;
  }
}

.form-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 25rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
  
  &:last-child {
    border-bottom: none;
  }
  
  .label {
    color: #333;
  }
  
  .picker-value {
    color: #666;
  }
  
  .stepper {
    display: flex;
    align-items: center;
    
    .btn {
      width: 60rpx;
      height: 60rpx;
      line-height: 60rpx;
      text-align: center;
      background: #f5f5f5;
      border-radius: 8rpx;
      font-size: 36rpx;
    }
    
    .count {
      width: 80rpx;
      text-align: center;
      font-size: 30rpx;
    }
  }
  
  .remark-input {
    flex: 1;
    margin-left: 30rpx;
    height: 150rpx;
    padding: 20rpx;
    background: #f9f9f9;
    border-radius: 8rpx;
  }
}

.fee-row {
  display: flex;
  justify-content: space-between;
  padding: 20rpx 0;
  font-size: 28rpx;
  
  .discount {
    color: #ff6b35;
  }
  
  &.total {
    border-top: 1rpx solid #f5f5f5;
    font-weight: bold;
    font-size: 32rpx;
    
    .total-price {
      color: #ff6b35;
    }
  }
}

.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx;
  background: #fff;
  box-shadow: 0 -2rpx 10rpx rgba(0,0,0,0.1);
  
  .pay-btn {
    height: 88rpx;
    line-height: 88rpx;
    text-align: center;
    background: #ff6b35;
    color: #fff;
    border-radius: 44rpx;
    font-size: 32rpx;
  }
}
</style>
