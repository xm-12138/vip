<template>
	<view class="container">
		<!-- 顶部标题栏 -->
		<view class="header">
			<text class="header-title">车鲁班一站式服务中心</text>
			<view class="header-right">
				<text class="icon">⋯</text>
				<text class="icon">⊙</text>
			</view>
		</view>
		
		<!-- 统计模块 -->
		<view class="stats-container" @click="navigateToStatistics">
			<view class="stats-header">
				<text class="stats-icon">📊</text>
				<text class="stats-title">今日统计</text>
				<text class="stats-arrow">›</text>
			</view>
			<view class="stats-content">
				<view class="stats-row">
					<view class="stats-item">
						<span class="stats-label">今日营业额</span>
						<span class="stats-value">¥{{ todayStats.turnover }}</span>
						<span class="stats-sub-label">昨日 ¥{{ yesterdayStats.turnover }}</span>
					</view>
				</view>
				<view class="stats-row">
					<view class="stats-item">
						<span class="stats-label">新开卡</span>
						<span class="stats-value">{{ todayStats.newCards }}</span>
						<span class="stats-sub-label">昨日 {{ yesterdayStats.newCards }}</span>
					</view>
					<view class="stats-item">
						<span class="stats-label">划卡次数</span>
						<span class="stats-value stats-value-positive">{{ todayStats.usedCards }}</span>
						<span class="stats-sub-label">昨日 {{ yesterdayStats.usedCards }}</span>
					</view>
				</view>
			</view>
		</view>

		<!-- 功能卡片网格 -->
		<view class="cards-container">
			<view 
				class="card" 
				v-for="(card, index) in cards" 
				:key="index"
				:style="{ backgroundColor: card.bgColor }"
				@click="handleCardClick(card)"
			>
				<view class="card-icon-wrapper" :style="{ borderColor: card.iconBorderColor }">
					<text class="card-icon" :style="{ color: card.iconColor }">{{ card.icon }}</text>
				</view>
				<text class="card-text" :style="{ color: card.textColor }">{{ card.text }}</text>
			</view>
		</view>
	</view>
</template>

<script>
import { recognizePlate } from '../../api/ocr.js'
import { getStatistics } from '../../api/statistics.js'
import store from '../../store/index.js'

export default {
	data() {
		return {
			todayStats: {
				turnover: '0.00',
				newCards: 0,
				usedCards: 0
			},
			yesterdayStats: {
				turnover: '0.00',
				newCards: 0,
				usedCards: 0
			},
			cards: [
					{
						text: '会员开卡',
						icon: '💳',
						bgColor: '#FFFFFF',
						iconColor: '#1890FF',
						iconBorderColor: '#1890FF',
						textColor: '#333333',
						path: '/pages/member-card/index'
					},
					{
						text: '充值 划卡',
						icon: '👛',
						bgColor: '#1A1A1A',
						iconColor: '#FFFFFF',
						iconBorderColor: 'transparent',
						textColor: '#FFFFFF',
						path: '/pages/member-list/index'
					},
					{
						text: '销售开单',
						icon: '🛍️',
						bgColor: '#FF6B35',
						iconColor: '#FFFFFF',
						iconBorderColor: 'transparent',
						textColor: '#FFFFFF',
						path: ''
					},
					{
						text: '退出登录',
						icon: '👤',
						bgColor: '#87CEEB',
						iconColor: '#FFFFFF',
						iconBorderColor: 'transparent',
						textColor: '#FFFFFF',
						path: ''
					},
					{
						text: '扫车牌',
						icon: '📷',
						bgColor: '#F5F5F5',
						iconColor: '#1890FF',
						iconBorderColor: '#1890FF',
						textColor: '#333333',
						path: ''
					}
				]
			}
		},
		onLoad() {
			this.fetchStatistics();
		},
		methods: {
			handleCardClick(card) {
				// 扫车牌功能单独处理
				if (card.text === '扫车牌') {
					this.handleScanPlate();
				} else if (card.text === '退出登录') {
					this.handleLogout();
				} else if (card.path) {
					uni.navigateTo({
						url: card.path
					});
				} else {
					uni.showToast({
						title: card.text + '功能开发中',
						icon: 'none'
					});
				}
			},
			
			// 处理退出登录
			handleLogout() {
				uni.showModal({
					title: '确认退出',
					content: '确定要退出登录吗？',
					success: (res) => {
						if (res.confirm) {
							// 调用store的退出登录方法
							store.user.logout();
							
							// 跳转到登录页
							uni.redirectTo({
								url: '/pages/login/index'
							});
						}
					}
				});
			},
			
			/**
			 * 处理扫车牌逻辑
			 */
			async handleScanPlate() {
				try {
					// 1. 调起相机拍照
					const chooseRes = await new Promise((resolve, reject) => {
						uni.chooseImage({
							count: 1,
							sourceType: ['camera'], // 仅相机
							sizeType: ['compressed'], // 压缩图片提高上传速度
							success: resolve,
							fail: reject
						});
					});
					
					// 2. 获取图片路径
					const filePath = (chooseRes.tempFilePaths && chooseRes.tempFilePaths[0]) || 
					                 (chooseRes.tempFiles && chooseRes.tempFiles[0] && chooseRes.tempFiles[0].path);
					
					if (!filePath) {
						return uni.showToast({ 
							title: '未获取到照片', 
							icon: 'none' 
						});
					}

					// 3. 显示加载提示
					uni.showLoading({ title: '识别中...' });
					
					// 4. 上传识别 - 现在ocr.js已经直接返回车牌字符串
					const plateNumber = await recognizePlate(filePath);
					uni.hideLoading();

					if (!plateNumber) {
						return uni.showToast({ 
							title: '未识别到车牌', 
							icon: 'none' 
						});
					}

					// 5. 识别成功，跳转会员列表并携带参数自动搜索
					uni.navigateTo({
						url: `/pages/member-list/index?plate=${encodeURIComponent(plateNumber)}`
					});
					
				} catch (error) {
					console.error('handleScanPlate error:', error);
					uni.hideLoading();
					uni.showToast({ 
						title: error.message || '识别失败，请重试', 
						icon: 'none',
						duration: 2000
					});
				}
			},
			
			// 获取统计数据
		async fetchStatistics() {
			try {
				// 尝试调用API获取统计数据
				const res = await getStatistics();
				console.log('首页获取统计数据响应:', res);
				
				// 检查响应格式 - 后端返回code为1表示成功，同时兼容0和无code的情况
				if (res && (res.code === 1 || res.code === 0 || !res.code)) {
					const data = res.data || res;
					console.log('首页统计数据:', data);
					
					// 处理后端返回的新格式：todayTurnover、yesterdayTurnover等直接字段
					if (data.todayTurnover !== undefined || data.yesterdayTurnover !== undefined) {
						// 直接更新首页统计数据，处理null值
						this.todayStats = {
							turnover: data.todayTurnover !== undefined && data.todayTurnover !== null ? String(data.todayTurnover) : '0.00',
							newCards: data.todayNewCards !== undefined && data.todayNewCards !== null ? data.todayNewCards : 0,
							usedCards: data.todaySwipingTimes !== undefined && data.todaySwipingTimes !== null ? data.todaySwipingTimes : 0
						};
						this.yesterdayStats = {
							turnover: data.yesterdayTurnover !== undefined && data.yesterdayTurnover !== null ? String(data.yesterdayTurnover) : '0.00',
							newCards: data.yesterdayNewCards !== undefined && data.yesterdayNewCards !== null ? data.yesterdayNewCards : 0,
							usedCards: data.yesterdaySwipingTimes !== undefined && data.yesterdaySwipingTimes !== null ? data.yesterdaySwipingTimes : 0
						};
						// // 详细日志记录
						// console.log('首页今日统计数据:', this.todayStats);
						// console.log('首页昨日统计数据:', this.yesterdayStats);
						// console.log('客户总数:', data.customerCount);
						// console.log('计次卡总数:', data.countCardCount);
						// console.log('年卡总数:', data.yearCardCount);
						// console.log('储值卡总数:', data.valueCardCount);
						// console.log('套餐卡总数:', data.comboCardCount);
						// // 卡剩余信息统计日志
						// console.log('计次卡剩余次数:', data.countCardRemainingCount);
						// console.log('年卡剩余天数:', data.yearCardRemainingDays);
						// console.log('储值卡剩余金额:', data.valueCardRemainingAmount);
						// console.log('套餐卡剩余次数:', data.comboCardRemainingCount);
					} else if (data.today && data.yesterday) {
						console.warn('使用旧统计数据格式');
						this.todayStats = data.today || this.todayStats;
						this.yesterdayStats = data.yesterday || this.yesterdayStats;
					} else {
						console.warn('统计数据格式不符合预期，使用默认数据');
						this.setMockStatistics();
					}
				} else {
					console.warn('统计数据格式不符合预期，使用默认数据');
					// 使用模拟数据作为备选
					this.setMockStatistics();
				}
			} catch (error) {
				console.error('获取统计数据失败:', error);
				// 发生错误时使用模拟数据
				this.setMockStatistics();
			}
		},
			
			// 设置模拟统计数据
			setMockStatistics() {
				this.todayStats = {
					turnover: '0.00',
					newCards: 0,
					usedCards: 3
				};
				this.yesterdayStats = {
					turnover: '0.00',
					newCards: 0,
					usedCards: 11
				};
			},
			
			// 跳转到数据统计页面
			navigateToStatistics() {
				uni.navigateTo({
					url: '/pages/statistics/index'
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background: linear-gradient(180deg, #87CEEB 0%, #4682B4 100%);
		padding: 0 30rpx;
		padding-top: 140rpx;
		padding-bottom: 60rpx;
		box-sizing: border-box;
	}

	.header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 40rpx;
		padding: 0 20rpx;
	}

	.header-title {
		font-size: 36rpx;
		font-weight: bold;
		color: #FFFFFF;
		flex: 1;
		text-align: center;
	}

	.header-right {
		display: flex;
		gap: 20rpx;
	}

	.header-right .icon {
		font-size: 40rpx;
		color: #FFFFFF;
	}

	/* 统计模块样式 */
	.stats-container {
		background-color: rgba(255, 255, 255, 0.95);
		border-radius: 20rpx;
		padding: 30rpx;
		margin-bottom: 40rpx;
		box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.1);
	}

	.stats-header {
		display: flex;
		align-items: center;
		margin-bottom: 30rpx;
	}

	.stats-icon {
		font-size: 40rpx;
		margin-right: 10rpx;
	}

	.stats-title {
		font-size: 32rpx;
		font-weight: bold;
		color: #333333;
	}

	.stats-arrow {
		font-size: 36rpx;
		color: #999999;
		margin-left: auto;
	}

	.stats-container {
		cursor: pointer;
		transition: transform 0.2s;
	}

	.stats-container:active {
		transform: scale(0.98);
	}

	.stats-content {
		width: 100%;
	}

	.stats-row {
		display: flex;
		justify-content: space-between;
		margin-bottom: 20rpx;
		padding-bottom: 20rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.stats-row:last-child {
		margin-bottom: 0;
		padding-bottom: 0;
		border-bottom: none;
	}

	.stats-item {
		flex: 1;
		text-align: center;
		padding: 10rpx 5rpx;
	}

	.stats-label {
		font-size: 26rpx;
		color: #666666;
		margin-bottom: 10rpx;
	}

	.stats-sub-label {
		font-size: 22rpx;
		color: #999999;
		margin-top: 5rpx;
	}

	.stats-value {
		font-size: 36rpx;
		font-weight: bold;
		color: #333333;
		display: block;
		margin: 8rpx 0;
	}

	.stats-value-positive {
		color: #52C41A;
	}

	.cards-container {
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 30rpx;
		padding: 0 10rpx;
	}

	.card {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 50rpx 30rpx;
		border-radius: 20rpx;
		box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.1);
		transition: transform 0.2s;
	}

	.card:active {
		transform: scale(0.95);
	}

	.card-icon-wrapper {
		width: 120rpx;
		height: 120rpx;
		border-radius: 50%;
		border: 4rpx solid;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 20rpx;
		background-color: rgba(255, 255, 255, 0.1);
	}

	.card-icon {
		font-size: 60rpx;
	}

	.card-text {
		font-size: 28rpx;
		font-weight: 500;
	}
</style>
