<template>
	<view class="statistics-container">
		<!-- 页面标题
		<view class="page-header">
			<view class="back-button" @click="handleBack">
				<text class="back-icon">‹</text>
			</view>
			<text class="page-title">数据统计</text>
			<view class="header-placeholder"></view>
		</view> -->

		<!-- 营业额统计 -->
		<view class="turnover-section">
			<text class="section-label">今日营业额（元）</text>
			<text class="turnover-value">{{ statisticsData.turnoverToday }}</text>
			<text class="yesterday-label">昨日{{ statisticsData.turnoverYesterday }}</text>
		</view>

		<!-- 开卡划卡统计 -->
		<view class="cards-stats-row">
			<view class="stat-item">
				<text class="stat-label">今日开卡</text>
				<text class="stat-value">{{ statisticsData.newCardsToday }}</text>
				<text class="stat-yesterday">昨日{{ statisticsData.newCardsYesterday }}</text>
			</view>
			<view class="stat-item">
				<text class="stat-label">今日划卡</text>
				<text class="stat-value stat-value-positive">{{ statisticsData.usedCardsToday }}</text>
				<text class="stat-yesterday">昨日{{ statisticsData.usedCardsYesterday }}</text>
			</view>
		</view>

		<!-- 客户总数 -->
		<view class="total-section">
			<text class="total-label">客户总数</text>
			<text class="total-value">{{ statisticsData.totalCustomers }}</text>
		</view>

		<!-- 卡类型统计 -->
		<view class="card-types-section">
			<view class="card-type-item">
				<text class="card-type-label">计次卡总数</text>
				<text class="card-type-value">{{ statisticsData.totalCountCards }}</text>
				<text class="card-type-sub">剩余总次数 {{ statisticsData.remainingCount }}</text>
			</view>
			<view class="card-type-item">
				<text class="card-type-label">储值卡总数</text>
				<text class="card-type-value">{{ statisticsData.totalStoredValueCards }}</text>
				<text class="card-type-sub">剩余总金额 {{ statisticsData.remainingStoredValue }}</text>
			</view>
			<view class="card-type-item">
				<text class="card-type-label">年卡总数</text>
				<text class="card-type-value">{{ statisticsData.totalYearCards }}</text>
				<text class="card-type-sub">剩余总天数 {{ statisticsData.remainingYearCardDays || 'null' }}</text>
			</view>
			<view class="card-type-item">
				<text class="card-type-label">套餐卡总数</text>
				<text class="card-type-value">{{ statisticsData.totalPackageCards }}</text>
				<text class="card-type-sub">使用中总卡数 {{ statisticsData.activePackageCards }}</text>
			</view>
		</view>

		<!-- 功能入口 -->
		<view class="features-section">
			<view class="feature-item" @click="handleFeatureClick('storedValue')">
				<view class="feature-icon">
					<text class="feature-icon-emoji">📋</text>
				</view>
				<text class="feature-label">储值记录</text>
			</view>
			<view class="feature-item" @click="handleFeatureClick('cardUse')">
				<view class="feature-icon">
					<text class="feature-icon-emoji">📝</text>
				</view>
				<text class="feature-label">划卡记录</text>
			</view>
			<view class="feature-item" @click="handleFeatureClick('sales')">
				<view class="feature-icon">
					<text class="feature-icon-emoji">📊</text>
				</view>
				<text class="feature-label">销售记录</text>
			</view>
			<view class="feature-item" @click="handleFeatureClick('commission')">
				<view class="feature-icon">
					<text class="feature-icon-emoji">💰</text>
				</view>
				<text class="feature-label">员工提成</text>
			</view>
			<view class="feature-item" @click="handleFeatureClick('activity')">
				<view class="feature-icon">
					<text class="feature-icon-emoji">🔥</text>
				</view>
				<text class="feature-label">客户活跃度</text>
			</view>
			<view class="feature-item disabled">
				<view class="feature-icon">
					<text class="feature-icon-emoji">🔄</text>
				</view>
				<text class="feature-label">敬请期待</text>
			</view>
		</view>

		<!-- 底部导航 -->
		<view class="bottom-nav">
			<view class="nav-item active">
				<text class="nav-icon">📊</text>
				<text class="nav-label">数据统计</text>
			</view>
			<view class="nav-item" @click="navigateToMember">
				<text class="nav-icon">👥</text>
				<text class="nav-label">客户管理</text>
			</view>
		</view>
	</view>
</template>

<script>
import { getStatistics } from '../../api/statistics.js'

export default {
	data() {
		return {
			statisticsData: {
				turnoverToday: '0.00',
				turnoverYesterday: '0.00',
				newCardsToday: 0,
				newCardsYesterday: 0,
				usedCardsToday: 0,
				usedCardsYesterday: 0,
				totalCustomers: 0,
				totalCountCards: 0,
				remainingCount: 0,
				totalStoredValueCards: 0,
				remainingStoredValue: '0.00',
				totalYearCards: 0,
				remainingYearCardDays: null,
				totalPackageCards: 0,
				activePackageCards: 0
			},
			isLoading: false // 加载状态
		}
	},
	mounted() {
		this.fetchStatisticsData()
	},
	methods: {
		// 返回上一页
		handleBack() {
			uni.navigateBack()
		},

		// 获取统计数据
		async fetchStatisticsData() {
			try {
				this.isLoading = true
				// 调用API获取完整统计数据
				const res = await getStatistics()
				
				// 检查响应格式 - 后端返回code为1表示成功
				if (res && res.code === 1 && res.data) {
					console.log('获取统计数据成功:', res.data)
					// 映射后端数据到页面显示格式
					this.updateStatisticsData(res.data)
				} else {
					console.warn('统计数据格式不符合预期:', res)
					// 显示错误提示
					uni.showToast({
						title: '获取统计数据格式异常',
						icon: 'none'
					})
				}
			} catch (error) {
				console.error('获取统计数据失败:', error)
				// 显示错误提示
				uni.showToast({
					title: '获取统计数据失败',
					icon: 'none'
				})
			} finally {
				this.isLoading = false
			}
		},
		
		// 更新统计数据，处理不同的后端返回格式
		updateStatisticsData(data) {
			console.log('原始数据:', data);
			
			// 直接更新所有字段，不再进行条件判断
			// 这样无论数据格式如何，只要存在相应字段就会更新
			this.statisticsData = {
				...this.statisticsData,
				// 营业额和卡片数量统计 - 处理null值
				turnoverToday: data.todayTurnover !== undefined && data.todayTurnover !== null ? data.todayTurnover.toString() : this.statisticsData.turnoverToday,
				turnoverYesterday: data.yesterdayTurnover !== undefined && data.yesterdayTurnover !== null ? data.yesterdayTurnover.toString() : this.statisticsData.turnoverYesterday,
				newCardsToday: data.todayNewCards !== undefined && data.todayNewCards !== null ? data.todayNewCards : this.statisticsData.newCardsToday,
				newCardsYesterday: data.yesterdayNewCards !== undefined && data.yesterdayNewCards !== null ? data.yesterdayNewCards : this.statisticsData.newCardsYesterday,
				usedCardsToday: data.todaySwipingTimes !== undefined && data.todaySwipingTimes !== null ? data.todaySwipingTimes : this.statisticsData.usedCardsToday,
				usedCardsYesterday: data.yesterdaySwipingTimes !== undefined && data.yesterdaySwipingTimes !== null ? data.yesterdaySwipingTimes : this.statisticsData.usedCardsYesterday,
				// 新增的客户和卡类型统计字段 - 处理null值
				totalCustomers: data.customerCount !== undefined && data.customerCount !== null ? data.customerCount : this.statisticsData.totalCustomers,
				totalCountCards: data.countCardCount !== undefined && data.countCardCount !== null ? data.countCardCount : this.statisticsData.totalCountCards,
				totalYearCards: data.yearCardCount !== undefined && data.yearCardCount !== null ? data.yearCardCount : this.statisticsData.totalYearCards,
				totalStoredValueCards: data.valueCardCount !== undefined && data.valueCardCount !== null ? data.valueCardCount : this.statisticsData.totalStoredValueCards,
				totalPackageCards: data.comboCardCount !== undefined && data.comboCardCount !== null ? data.comboCardCount : this.statisticsData.totalPackageCards,
				// 新增卡剩余信息统计字段 - 处理null值
				remainingCount: data.countCardRemainingCount !== undefined && data.countCardRemainingCount !== null ? data.countCardRemainingCount : this.statisticsData.remainingCount,
				remainingYearCardDays: data.yearCardRemainingDays !== undefined && data.yearCardRemainingDays !== null ? data.yearCardRemainingDays : this.statisticsData.remainingYearCardDays,
				remainingStoredValue: data.valueCardRemainingAmount !== undefined && data.valueCardRemainingAmount !== null ? data.valueCardRemainingAmount.toString() : this.statisticsData.remainingStoredValue,
				activePackageCards: data.comboCardRemainingCount !== undefined && data.comboCardRemainingCount !== null ? data.comboCardRemainingCount : this.statisticsData.activePackageCards
			};
			console.log('更新后的统计数据:', this.statisticsData);
			// 保留对cardStatistics格式的兼容处理，这是可选的额外支持
			if (data.cardStatistics) {
				this.statisticsData = {
					...this.statisticsData,
					totalCountCards: data.cardStatistics.totalCountCards !== undefined ? data.cardStatistics.totalCountCards : this.statisticsData.totalCountCards,
					remainingCount: data.cardStatistics.remainingCount !== undefined ? data.cardStatistics.remainingCount : this.statisticsData.remainingCount,
					totalStoredValueCards: data.cardStatistics.totalStoredValueCards !== undefined ? data.cardStatistics.totalStoredValueCards : this.statisticsData.totalStoredValueCards,
					remainingStoredValue: data.cardStatistics.remainingStoredValue !== undefined ? data.cardStatistics.remainingStoredValue : this.statisticsData.remainingStoredValue,
					totalYearCards: data.cardStatistics.totalYearCards !== undefined ? data.cardStatistics.totalYearCards : this.statisticsData.totalYearCards,
					remainingYearCardDays: data.cardStatistics.remainingYearCardDays !== undefined ? data.cardStatistics.remainingYearCardDays : this.statisticsData.remainingYearCardDays,
					totalPackageCards: data.cardStatistics.totalPackageCards !== undefined ? data.cardStatistics.totalPackageCards : this.statisticsData.totalPackageCards,
					activePackageCards: data.cardStatistics.activePackageCards !== undefined ? data.cardStatistics.activePackageCards : this.statisticsData.activePackageCards
				};
				console.log('应用cardStatistics格式数据后的统计数据:', this.statisticsData);
			}
			
			// 保留对today/yesterday嵌套格式的兼容处理
			if (data.today && data.today.turnover !== undefined) {
				this.statisticsData.turnoverToday = String(data.today.turnover);
				this.statisticsData.newCardsToday = data.today.newCards !== undefined ? data.today.newCards : this.statisticsData.newCardsToday;
				this.statisticsData.usedCardsToday = data.today.usedCards !== undefined ? data.today.usedCards : this.statisticsData.usedCardsToday;
			}
			if (data.yesterday && data.yesterday.turnover !== undefined) {
				this.statisticsData.turnoverYesterday = String(data.yesterday.turnover);
				this.statisticsData.newCardsYesterday = data.yesterday.newCards !== undefined ? data.yesterday.newCards : this.statisticsData.newCardsYesterday;
				this.statisticsData.usedCardsYesterday = data.yesterday.usedCards !== undefined ? data.yesterday.usedCards : this.statisticsData.usedCardsYesterday;
			}
			console.log('统计数据更新完成');
		},

		// 处理功能入口点击
		handleFeatureClick(type) {
			// 根据不同类型跳转到相应页面或显示提示
			switch (type) {
				case 'storedValue':
					// 跳转到储值记录页面
					uni.showToast({
						title: '跳转到储值记录',
						icon: 'none'
					})
					break
				case 'cardUse':
					// 跳转到划卡记录页面
					uni.navigateTo({
						url: '/pages/swipe-record/index'
					})
					break
				case 'sales':
					// 跳转到销售记录页面
					uni.showToast({
						title: '跳转到销售记录',
						icon: 'none'
					})
					break
				case 'commission':
					// 跳转到员工提成页面
					uni.showToast({
						title: '跳转到员工提成',
						icon: 'none'
					})
					break
				case 'activity':
					// 跳转到客户活跃度页面
					uni.showToast({
						title: '跳转到客户活跃度',
						icon: 'none'
					})
					break
			}
		},

		// 跳转到客户管理页面
		navigateToMember() {
			uni.switchTab({
				url: '/pages/member-list/index'
			})
		}
	}
}
</script>

<style scoped>
.statistics-container {
	min-height: 100vh;
	background-color: #f5f5f5;
	display: flex;
	flex-direction: column;
	padding-bottom: 150rpx; /* 增加底部内边距，确保内容不被底部导航遮挡 */
	padding-top: var(--status-bar-height, 0); /* 适配状态栏高度 */
}

/* 页面标题 */
.page-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 40rpx 30rpx 20rpx;
	background-color: #ffffff;
	position: relative;
}

.back-button {
	width: 50rpx;
	height: 50rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.back-icon {
	font-size: 44rpx;
	color: #333333;
}

.page-title {
	font-size: 36rpx;
	font-weight: bold;
	color: #333333;
}

.header-placeholder {
	width: 50rpx;
}

/* 营业额统计 */
.turnover-section {
	background-color: #1677ff;
	color: #ffffff;
	padding: 40rpx 30rpx;
	text-align: center;
}

.section-label {
	font-size: 28rpx;
	opacity: 0.9;
}

.turnover-value {
	font-size: 64rpx;
	font-weight: bold;
	margin: 20rpx 0;
	display: block;
}

.yesterday-label {
	font-size: 24rpx;
	opacity: 0.8;
}

/* 开卡划卡统计 */
.cards-stats-row {
	display: flex;
	background-color: #ffffff;
	padding: 30rpx;
	margin-bottom: 20rpx;
}

.stat-item {
	flex: 1;
	text-align: center;
}

.stat-label {
	font-size: 28rpx;
	color: #666666;
}

.stat-value {
	font-size: 48rpx;
	font-weight: bold;
	color: #333333;
	margin: 10rpx 0;
	display: block;
}

.stat-value-positive {
	color: #52C41A;
}

.stat-yesterday {
	font-size: 24rpx;
	color: #999999;
}

/* 客户总数 */
.total-section {
	display: flex;
	justify-content: space-between;
	align-items: center;
	background-color: #ffffff;
	padding: 30rpx;
	margin-bottom: 20rpx;
}

.total-label {
	font-size: 28rpx;
	color: #333333;
}

.total-value {
	font-size: 36rpx;
	font-weight: bold;
	color: #1677ff;
}

/* 卡类型统计 */
.card-types-section {
	display: grid;
	grid-template-columns: 1fr 1fr;
	gap: 20rpx;
	padding: 0 30rpx 20rpx;
}

.card-type-item {
	background-color: #ffffff;
	padding: 30rpx;
	border-radius: 16rpx;
}

.card-type-label {
	font-size: 28rpx;
	color: #666666;
	margin-bottom: 10rpx;
	display: block;
}

.card-type-value {
	font-size: 40rpx;
	font-weight: bold;
	color: #333333;
	display: block;
	margin-bottom: 5rpx;
}

.card-type-sub {
	font-size: 22rpx;
	color: #999999;
}

/* 功能入口 */
.features-section {
	display: grid;
	grid-template-columns: 1fr 1fr 1fr;
	gap: 20rpx;
	padding: 0 30rpx 20rpx;
}

.feature-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	background-color: #ffffff;
	padding: 30rpx 0;
	border-radius: 16rpx;
	cursor: pointer;
}

.feature-item.disabled {
	opacity: 0.6;
}

.feature-icon {
	width: 100rpx;
	height: 100rpx;
	border-radius: 50%;
	background-color: #f5f5f5;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 20rpx;
}

.feature-icon-emoji {
	font-size: 50rpx;
}

.feature-label {
	font-size: 26rpx;
	color: #333333;
}

/* 底部导航 */
.bottom-nav {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	display: flex;
	background-color: #ffffff;
	box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.1);
	z-index: 999; /* 确保导航栏在最上层 */
	padding-bottom: env(safe-area-inset-bottom, 0); /* 适配iPhone底部安全区域 */
}

.nav-item {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 20rpx 0;
	cursor: pointer;
}

.nav-item.active .nav-label {
	color: #1677ff;
}

.nav-icon {
	font-size: 44rpx;
	margin-bottom: 10rpx;
}

.nav-label {
	font-size: 24rpx;
	color: #666666;
}
</style>