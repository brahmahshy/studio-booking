<template>
  <view class="booking-calendar-page">
    <!-- 月份选择 -->
    <view class="month-selector">
      <text class="arrow" @click="prevMonth">◀</text>
      <text class="month">{{ currentYear }}年{{ currentMonth }}月</text>
      <text class="arrow" @click="nextMonth">▶</text>
    </view>

    <!-- 日历 -->
    <view class="calendar">
      <view class="week-header">
        <text v-for="day in weekDays" :key="day">{{ day }}</text>
      </view>
      <view class="days">
        <view 
          v-for="(day, index) in calendarDays" 
          :key="index"
          class="day"
          :class="{ 
            'disabled': day.disabled, 
            'today': day.isToday,
            'selected': day.date === selectedDate 
          }"
          @click="selectDate(day)"
        >
          <text>{{ day.day }}</text>
        </view>
      </view>
    </view>

    <!-- 时段选择 -->
    <view class="time-section" v-if="selectedDate">
      <view class="section-title">{{ selectedDate }} 可预约时段</view>
      <view class="time-slots">
        <view 
          v-for="slot in timeSlots" 
          :key="slot"
          class="time-slot"
          :class="{ selected: selectedTime === slot }"
          @click="selectTime(slot)"
        >
          {{ slot }}
        </view>
      </view>
    </view>

    <!-- 底部按钮 -->
    <view class="bottom-bar">
      <view class="selected-info" v-if="selectedDate && selectedTime">
        已选：{{ selectedDate }} {{ selectedTime }}
      </view>
      <view class="next-btn" @click="goToForm" :class="{ disabled: !selectedDate || !selectedTime }">
        下一步
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      weekDays: ['一', '二', '三', '四', '五', '六', '日'],
      currentYear: new Date().getFullYear(),
      currentMonth: new Date().getMonth() + 1,
      selectedDate: '',
      selectedTime: '',
      timeSlots: []
    }
  },
  
  computed: {
    calendarDays() {
      const days = []
      const firstDay = new Date(this.currentYear, this.currentMonth - 1, 1).getDay()
      const daysInMonth = new Date(this.currentYear, this.currentMonth, 0).getDate()
      const today = new Date()
      
      // 填充空白
      for (let i = 0; i < firstDay; i++) {
        days.push({ day: '', disabled: true })
      }
      
      // 填充日期
      for (let i = 1; i <= daysInMonth; i++) {
        const date = `${this.currentYear}-${String(this.currentMonth).padStart(2, '0')}-${String(i).padStart(2, '0')}`
        const isPast = new Date(this.currentYear, this.currentMonth - 1, i) < new Date(today.getFullYear(), today.getMonth(), today.getDate())
        
        days.push({
          day: i,
          date: date,
          disabled: isPast,
          isToday: date === this.formatDate(today)
        })
      }
      
      return days
    }
  },
  
  methods: {
    formatDate(date) {
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
    },
    
    prevMonth() {
      if (this.currentMonth === 1) {
        this.currentMonth = 12
        this.currentYear--
      } else {
        this.currentMonth--
      }
    },
    
    nextMonth() {
      if (this.currentMonth === 12) {
        this.currentMonth = 1
        this.currentYear++
      } else {
        this.currentMonth++
      }
    },
    
    selectDate(day) {
      if (day.disabled || !day.date) return
      this.selectedDate = day.date
      this.selectedTime = ''
      // 模拟获取可用时段
      this.timeSlots = ['09:00', '10:00', '11:00', '13:00', '14:00', '15:00', '16:00', '17:00']
    },
    
    selectTime(slot) {
      this.selectedTime = slot
    },
    
    goToForm() {
      if (!this.selectedDate || !this.selectedTime) return
      uni.navigateTo({
        url: `/pages/booking/form?date=${this.selectedDate}&time=${this.selectedTime}`
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.booking-calendar-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 150rpx;
}

.month-selector {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx;
  background: #fff;
  
  .arrow {
    font-size: 32rpx;
    padding: 20rpx;
  }
  
  .month {
    font-size: 32rpx;
    font-weight: bold;
  }
}

.calendar {
  background: #fff;
  padding: 20rpx;
  
  .week-header {
    display: flex;
    
    text {
      flex: 1;
      text-align: center;
      font-size: 26rpx;
      color: #999;
      padding: 20rpx 0;
    }
  }
  
  .days {
    display: flex;
    flex-wrap: wrap;
    
    .day {
      width: 14.28%;
      text-align: center;
      padding: 20rpx 0;
      
      text {
        display: inline-block;
        width: 60rpx;
        height: 60rpx;
        line-height: 60rpx;
        border-radius: 50%;
        font-size: 28rpx;
      }
      
      &.disabled text {
        color: #ccc;
      }
      
      &.today text {
        background: #e0f7ff;
        color: #1890ff;
      }
      
      &.selected text {
        background: #ff6b35;
        color: #fff;
      }
    }
  }
}

.time-section {
  background: #fff;
  padding: 30rpx;
  margin-top: 20rpx;
  
  .section-title {
    font-size: 28rpx;
    margin-bottom: 20rpx;
  }
  
  .time-slots {
    display: flex;
    flex-wrap: wrap;
    gap: 20rpx;
    
    .time-slot {
      padding: 20rpx 40rpx;
      background: #f5f5f5;
      border-radius: 8rpx;
      font-size: 26rpx;
      
      &.selected {
        background: #ff6b35;
        color: #fff;
      }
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
  
  .selected-info {
    text-align: center;
    font-size: 26rpx;
    color: #666;
    margin-bottom: 15rpx;
  }
  
  .next-btn {
    height: 88rpx;
    line-height: 88rpx;
    text-align: center;
    background: #ff6b35;
    color: #fff;
    border-radius: 44rpx;
    font-size: 30rpx;
    
    &.disabled {
      background: #ccc;
    }
  }
}
</style>
