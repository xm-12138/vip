<template>
  <view class="container">
    <view class="header">
      <text class="title">划卡记录</text>
    </view>
    
    <!-- 筛选条件区域 -->
    <view class="filter-area">
      <view class="filter-item" @click="showDatePicker = true">
        <text class="filter-label">日期范围</text>
        <text class="filter-value">{{ dateRangeText }}</text>
      </view>
      <view class="filter-item" @click="showCardTypePicker = true">
        <text class="filter-label">卡类型</text>
        <text class="filter-value">{{ selectedCardType === '' ? '全部' : cardTypeOptions[selectedCardType] }}</text>
      </view>
    </view>
    
    <!-- 搜索框 -->
    <view class="search-area">
      <input type="text" placeholder="搜索会员姓名或卡号" v-model="searchKeyword" @confirm="handleSearch" />
      <view class="search-btn" @click="handleSearch">搜索</view>
    </view>
    
    <!-- 划卡记录列表 -->
    <view class="record-list" v-if="records.length > 0">
      <view class="record-item" v-for="(record, index) in records" :key="record.id">
          <view class="record-main">
            <!-- 左侧信息区域 -->
            <view class="record-left">
              <view class="member-info">
                <text class="member-name">{{ record.memberName }}</text>
                <text class="license-plate">{{ record.licensePlate || '-' }}</text>
              </view>
              <view class="record-content">
                <view class="record-detail">
                  <text class="label">卡类型：</text>
                  <text class="value">{{ getCardTypeName(record.cardType) }}</text>
                </view>
                <view class="record-detail">
                  <text class="label">手机号：</text>
                  <text class="value">{{ record.memberPhone }}</text>
                </view>
                <view class="record-detail">
                  <text class="label">操作员：</text>
                  <text class="value">{{ record.employeeName || '系统' }}</text>
                </view>
                <view class="record-detail" v-if="record.carModel">
                  <text class="label">车型：</text>
                  <text class="value">{{ record.carModel }}</text>
                </view>
              </view>
            </view>
            
            <!-- 右侧时间和图片区域 -->
            <view class="record-right">
              <text class="swipe-time">{{ formatTime(record.swipingTime) }}</text>
              <!-- 图片显示区域 -->
              <view class="image-container" v-if="record.imagePath">
                <image class="record-image" :src="getImageUrl(record.imagePath)" mode="aspectFit" @click="previewImage(record.imagePath)"></image>
              </view>
            </view>
          </view>
        </view>
    </view>
    
    <!-- 空状态 -->
    <view class="empty-state" v-else>
      <text>暂无划卡记录</text>
    </view>
    
    <!-- 加载更多 -->
    <view class="load-more" v-if="hasMore" @click="loadMore">
      <text>{{ loading ? '加载中...' : '点击加载更多' }}</text>
    </view>
    
    <!-- 日期选择器 -->
    <uni-datetime-picker 
      type="daterange" 
      v-model="dateRange" 
      @change="onDateRangeChange" 
      :show="showDatePicker"
      @confirm="showDatePicker = false"
      @cancel="showDatePicker = false"
    ></uni-datetime-picker>
    
    <!-- 卡类型选择器 -->
    <uni-picker 
      :range="cardTypeOptionsArray" 
      :range-key="'label'" 
      v-model="cardTypeIndex" 
      @change="onCardTypeChange" 
      :show="showCardTypePicker"
      @confirm="showCardTypePicker = false"
      @cancel="showCardTypePicker = false"
    ></uni-picker>
  </view>
</template>

<script>
import { getSwipeRecords } from '@/api/statistics.js';

export default {
  data() {
    return {
      // 记录列表
      records: [],
      // 加载状态
      loading: false,
      hasMore: true,
      currentPage: 1,
      pageSize: 20,
      // 筛选条件
      searchKeyword: '',
      selectedCardType: '',
      dateRange: [],
      dateRangeText: '全部',
      // 选择器状态
      showDatePicker: false,
      showCardTypePicker: false,
      cardTypeIndex: 0,
      // 卡类型选项
      cardTypeOptions: {
        '1': '计次卡',
        '2': '年卡',
        '3': '储值卡',
        '4': '套餐卡'
      },
      cardTypeOptionsArray: [
        { value: '', label: '全部' },
        { value: '1', label: '计次卡' },
        { value: '2', label: '年卡' },
        { value: '3', label: '储值卡' },
        { value: '4', label: '套餐卡' }
      ]
    }
  },
  onLoad() {
      // 页面加载时获取数据
      this.fetchRecords();
    },
    onShow() {
      // 页面显示时确保数据正确加载
      if (this.records.length === 0) {
        this.fetchRecords();
      }
    },
  methods: {
    // 获取划卡记录
    async fetchRecords(refresh = false) {
      if (this.loading) return;
      
      this.loading = true;
      
      try {
        // 重置页码或使用当前页码
        if (refresh) {
          this.currentPage = 1;
          this.records = [];
          this.hasMore = true;
        }
        
        // 准备查询参数
        const params = {
          page: this.currentPage,
          pageSize: this.pageSize
        };
        
        // 添加搜索关键词
        if (this.searchKeyword) {
          params.keyword = this.searchKeyword;
        }
        
        // 添加卡类型筛选
        if (this.selectedCardType) {
          params.cardType = this.selectedCardType;
        }
        
        // 添加日期范围筛选
        if (this.dateRange && this.dateRange.length === 2) {
          params.startDate = this.dateRange[0];
          params.endDate = this.dateRange[1];
        }
   
        
        // 调用API获取数据
        const res = await getSwipeRecords(params);
        
        console.log('获取划卡记录响应:', res);
        
        // 检查响应格式（后端返回的数据在data字段中）
        if (res && res.data && res.data.list) {
          // 更新记录列表
          if (Array.isArray(res.data.list)) {
            this.records = refresh ? res.data.list : [...this.records, ...res.data.list];
            
            // 使用后端返回的分页信息
            this.hasMore = res.data.hasNextPage;
            
            // 设置当前页码
            this.currentPage = res.data.pageNum;
          }
        } else {
          console.warn('划卡记录数据格式不符合预期');
        }
        



        
      } catch (error) {
        console.error('获取划卡记录失败:', error);
        uni.showToast({
          title: '获取记录失败，请重试',
          icon: 'none'
        });
      } finally {
        this.loading = false;
      }
    },
    
    // 处理搜索
    handleSearch() {
      this.fetchRecords(true);
    },
    
    // 日期范围变化
    onDateRangeChange(e) {
      const [start, end] = e.detail.value;
      this.dateRange = [start, end];
      this.dateRangeText = `${start} 至 ${end}`;
      this.fetchRecords(true);
    },
    
    // 卡类型变化
    onCardTypeChange(e) {
      const index = e.detail.value;
      this.cardTypeIndex = index;
      this.selectedCardType = this.cardTypeOptionsArray[index].value;
      this.fetchRecords(true);
    },
    
    // 加载更多
    loadMore() {
      if (!this.loading && this.hasMore) {
        this.fetchRecords();
      }
    },
    
    // 格式化时间
    formatTime(timeStr) {
      if (!timeStr) return '';
      const date = new Date(timeStr);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}`;
    },
    
    // 获取卡类型名称
    getCardTypeName(cardType) {
      return this.cardTypeOptions[cardType] || '未知';
    },
    
    // 处理图片路径 - 直接使用后端传过来的原始路径
    getImageUrl(path) {
      return '' + path;
    },
    
    // 预览图片
    previewImage(imagePath) {
      if (!imagePath) return;
      
      const imageUrl = this.getImageUrl(imagePath);
      uni.previewImage({
        urls: [imageUrl],
        current: imageUrl
      });
    }
  }
}
</script>

<style lang="css" scoped>
.container {
  padding: 20rpx;
  background-color: #f5f5f5;
  min-height: 100vh;
}

.header {
  text-align: center;
  margin-bottom: 30rpx;
}

.title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.filter-area {
  display: flex;
  justify-content: space-between;
  background-color: #fff;
  border-radius: 10rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.filter-item {
  flex: 1;
  text-align: center;
  padding: 15rpx;
  border-radius: 6rpx;
  background-color: #f5f5f5;
  margin: 0 10rpx;
}

.filter-label {
  font-size: 28rpx;
  color: #666;
}

.filter-value {
  font-size: 28rpx;
  color: #333;
  margin-left: 10rpx;
}

.search-area {
  display: flex;
  background-color: #fff;
  border-radius: 10rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.search-area input {
  flex: 1;
  height: 70rpx;
  border: 1rpx solid #e0e0e0;
  border-radius: 6rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
}

.search-btn {
  width: 120rpx;
  height: 70rpx;
  background-color: #007aff;
  color: #fff;
  text-align: center;
  line-height: 70rpx;
  border-radius: 6rpx;
  margin-left: 20rpx;
  font-size: 28rpx;
}

.record-list {
  background-color: #fff;
  border-radius: 10rpx;
  overflow: hidden;
}

.record-item {
    padding: 30rpx;
    border-bottom: 1rpx solid #f0f0f0;
    border-radius: 10rpx;
    background-color: #fff;
    margin-bottom: 20rpx;
  }

  .record-item:last-child {
    border-bottom: none;
  }

  .record-main {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
  }

  .record-left {
    flex: 1;
    margin-right: 20rpx;
  }

  .record-right {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
  }

  .member-info {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;
  }

  .member-name {
    font-size: 32rpx;
    font-weight: bold;
    color: #333;
    margin-right: 20rpx;
  }

  .license-plate {
    font-size: 28rpx;
    color: #1890ff;
    padding: 4rpx 12rpx;
    background-color: #e6f7ff;
    border-radius: 4rpx;
  }

  .swipe-time {
    font-size: 26rpx;
    color: #666;
    margin-bottom: 15rpx;
  }

  .record-content {
    width: 100%;
  }

  .record-detail {
    display: flex;
    margin-bottom: 15rpx;
  }

  .record-detail:last-child {
    margin-bottom: 0;
  }
  
  /* 图片容器样式 */
  .image-container {
    display: flex;
    justify-content: flex-end;
  }
  
  /* 记录图片样式 */
  .record-image {
    width: 240rpx;
    height: 240rpx;
    border-radius: 8rpx;
    background-color: #f5f5f5;
  }

  .record-detail .label {
  font-size: 28rpx;
  color: #666;
  width: 120rpx;
}

.record-detail .value {
  font-size: 28rpx;
  color: #333;
  flex: 1;
}

.record-detail .amount {
  color: #e64340;
}

.empty-state {
  text-align: center;
  padding: 100rpx 0;
  color: #999;
  font-size: 28rpx;
  background-color: #fff;
  border-radius: 10rpx;
}

.load-more {
  text-align: center;
  padding: 30rpx 0;
  color: #999;
  font-size: 28rpx;
  background-color: #fff;
  border-radius: 10rpx;
  margin-top: 20rpx;
}

.load-more:active {
  background-color: #f5f5f5;
}
</style>