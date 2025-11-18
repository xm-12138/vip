<template>
	<view class="container">
		<!-- 充值对话框 -->
		<view v-if="rechargeDialogVisible" class="recharge-dialog-overlay">
			<view class="recharge-dialog">
				<view class="dialog-header">
					<text class="dialog-title">充值</text>
				</view>
				<view class="dialog-content">
					<!-- 车牌号显示 -->
					<view class="plate-info">
						<text class="plate-label">当前会员车牌号:</text>
						<text class="plate-value" v-if="currentRechargeItem">{{ currentRechargeItem.plateNumber }}</text>
					</view>
					
					<!-- 充值金额输入 -->
					<view class="input-group">
						<text class="input-label">充值金额</text>
						<input 
							class="input-field" 
							type="digit" 
							placeholder="请输入充值金额"
							v-model="rechargeForm.amount"
						/>
					</view>
					
					<!-- 充值次数输入 -->
					<view class="input-group">
						<text class="input-label">充值次数</text>
						<input 
							class="input-field" 
							type="number" 
							placeholder="请输入充值次数"
							v-model="rechargeForm.times"
						/>
					</view>
					
					<!-- 有效期输入 -->
					<view class="input-group">
						<text class="input-label">有效期</text>
						<input 
							class="input-field" 
							placeholder="不填写则为永久有效"
							v-model="rechargeForm.validity"
						/>
					</view>
					
					<!-- 备注输入 -->
					<view class="input-group">
						<text class="input-label">备注</text>
						<input 
							class="input-field" 
							placeholder="请输入相关备注"
							v-model="rechargeForm.remark"
						/>
					</view>
					
					<!-- 赠送项目 -->
					<view class="gift-section">
						<text class="gift-label">赠送项目</text>
						<button class="gift-add-btn" @click="addGiftItem">添加</button>
					</view>
				</view>
				<view class="dialog-footer">
					<button class="cancel-btn" @click="handleRechargeCancel">取消</button>
					<button class="confirm-btn" @click="handleRechargeConfirm">确认</button>
				</view>
			</view>
		</view>
		<!-- 搜索栏 -->
		<view class="search-section">
			<view class="search-bar">
				<text class="search-icon">🔍</text>
				<input 
					class="search-input" 
					placeholder="请输入相关关键字" 
					v-model="searchKeyword"
					@confirm="handleSearch"
				/>
			</view>
			<button class="search-btn" @click="handleSearch">搜索</button>
		</view>

		<!-- 会员卡列表 -->
		<scroll-view class="card-list" scroll-y @scrolltolower="handleLoadMore">
			<view 
				class="card-item" 
				v-for="(item, index) in filteredCardList" 
				:key="index"
			>
				<!-- 用户信息 -->
				<view class="user-info">
					<text class="phone-name">{{ item.phone }} {{ item.name }}</text>
					<view class="plate-tag">
						<text class="plate-text">{{ item.plateNumber }}</text>
					</view>
				</view>

				<!-- 剩余次数 -->
				<view class="remaining-info">
					<text class="remaining-text">剩余{{ item.remainingTimes }}次</text>
				</view>

				<!-- 操作按钮 -->
				<view class="action-buttons">
							<button class="action-btn more-btn" @click="handleMore(item)">更多</button>
							<button class="action-btn recharge-btn" @click="handleRecharge(item)">充值</button>
							<button class="action-btn swipe-btn" @click="handleSwipeCard(item)">划卡</button>
						</view>
						
						<!-- 划卡对话框 -->
						<view v-if="swipeCardDialogVisible" class="dialog-overlay">
							<view class="dialog-content">
								<view class="dialog-header">
									<text class="dialog-title">划卡确认</text>
								</view>
								<view class="dialog-body">
									<view class="input-group">
						<input 
							class="input-field" 
							placeholder="请输入相关备注"
							v-model="swipeCardForm.remark"
						/>
						<view class="camera-icon" @click="handleUploadImage">
							<text>📷</text>
						</view>
					</view>
					<!-- 图片预览区域 -->
					<view v-if="swipeCardForm.imagePath" class="image-preview-container">
						<img :src="swipeCardForm.imagePath" class="preview-image" mode="aspectFill" />
						<view class="remove-image-btn" @click="handleRemoveImage">
							<text>✕</text>
						</view>
					</view>
									<view class="collaborator-section">
										<text class="collaborator-label">添加协作员工</text>
										<view class="dropdown-icon">▼</view>
									</view>
								</view>
								<view class="dialog-footer">
									<button class="cancel-btn" @click="handleSwipeCardCancel">取消</button>
									<button class="confirm-btn" @click="handleSwipeCardConfirm">确定</button>
								</view>
							</view>
						</view>

				<!-- 次卡标识 -->
				<view class="card-type-badge">
					<view class="star-icon">
						<text class="star-text">★</text>
					</view>
					<text class="card-type-text">次卡</text>
				</view>
			</view>

			<!-- 空状态 -->
			<view v-if="filteredCardList.length === 0 && !loading" class="empty-state">
				<text class="empty-text">暂无会员卡数据</text>
			</view>
			
			<!-- 加载状态 -->
			<view v-if="loadingMore" class="loading-more">
				<text class="loading-text">加载中...</text>
			</view>
			
			<!-- 没有更多数据提示 -->
			<view v-if="!hasMore && cardList.length > 0" class="no-more">
				<text class="no-more-text">没有更多数据了</text>
			</view>
		</scroll-view>
	</view>
</template>

<script>
import { getMembers, swipeCard, recharge } from '../../api/member.js'
// 从member.js中获取BASE_URL
import { BASE_URL } from '../../api/member.js';

export default {
	created() {
  // 初始化时展示全部数据（如果需要）
  this.searchResult = this.cardList;
},
		data() {
			return {
				searchKeyword: '',
				// 从后端加载的会员卡列表，初始为空
				cardList: [],
				
    searchResult: [], // 用于存储后端返回的搜索结果
				loading: false,
				loadingMore: false, // 加载更多的加载状态
				errorMsg: '',
				// 分页相关数据
				currentPage: 1, // 当前页码
				pageSize: 10, // 每页数量
				hasMore: true, // 是否有更多数据
				totalCount: 0, // 总数据量
				// 充值对话框相关状态
				rechargeDialogVisible: false,
				currentRechargeItem: null,
				rechargeForm: {
					amount: '',
					times: '',
					validity: '',
					remark: '',
					giftItems: []
				},
				// 划卡对话框相关状态
				swipeCardDialogVisible: false,
				currentSwipeCardItem: null,
				swipeCardForm: {
					remark: '',
					imagePath: null // 存储图片路径，等待点击确定时上传
				}
			}
		},
		
		computed: {
				// 计算属性：决定显示哪个列表数据
				filteredCardList() {
					// 如果有搜索关键词且searchResult有数据，显示搜索结果
					if (this.searchKeyword.trim() && this.searchResult.length > 0) {
						return this.searchResult;
					}
					// 否则显示全部卡片列表
					return this.cardList;
				}
			},
			onLoad(options) {
				// 进入页面时从后端拉取数据
				this.fetchMembers();
			
			// 处理从扫车牌跳转过来携带的车牌参数
			if (options && options.plate) {
				// 解码并设置搜索关键词
				this.searchKeyword = decodeURIComponent(options.plate);
				console.log('自动搜索车牌:', this.searchKeyword);
				// 显示自动搜索提示
				uni.showToast({
					title: `正在搜索车牌: ${this.searchKeyword}`,
					icon: 'none',
					duration: 1000
				});
				// 自动调用搜索方法
				this.handleSearch();
			}
		},
		methods: {
			async fetchMembers(params = {}) {
				// 确保使用正确的页码 - 优先使用参数中的页码，否则使用当前页码
				const pageNum = params.pageNum !== undefined ? params.pageNum : this.currentPage || 1;
				
				// 判断是初始加载还是加载更多
				const isFirstPage = pageNum === 1;
				// 判断是否是搜索操作
				const isSearching = params.keyword || this.searchKeyword.trim();
				console.log('页码:', pageNum, '是否第一页:', isFirstPage, '是否搜索模式:', isSearching);
				
				// 设置相应的加载状态
				if (isFirstPage) {
					this.loading = true;
					// 如果是搜索模式的第一页，只重置搜索结果
					if (isSearching) {
						this.searchResult = [];
					} else {
						// 非搜索模式的第一页，重置主列表数据
						this.cardList = [];
					}
					this.hasMore = true;
					this.currentPage = 1;
				} else {
					this.loadingMore = true;
				}
				
				this.errorMsg = '';
				
				try {
					// 确保分页参数存在
				const requestParams = {
					pageNum: pageNum, // 使用之前计算好的页码，确保一致性
					pageSize: params.pageSize || this.pageSize,
					...params
				};
				console.log('发送请求参数:', requestParams);
				
				const res = await getMembers(requestParams);
				// 兼容多种后端返回结构：
				// 1) 直接数组: []
				// 2) { data: [...] }
				// 3) { members: [...] }
				// 4) 后端包装 { code: ..., data: { total: ..., records: [...] } }
				let list = [];
				let total = 0;
				
				if (Array.isArray(res)) {
					list = res;
				} else if (res && Array.isArray(res.data)) {
					list = res.data;
				} else if (res && res.members && Array.isArray(res.members)) {
					list = res.members;
				} else if (res && res.data && res.data.records && Array.isArray(res.data.records)) {
					list = res.data.records;
					total = res.data.total || 0;
				}
				
				// 保存总数据量
				this.totalCount = total;

				// 如果解析出了数组，则做字段映射，保证页面使用的字段存在
				if (Array.isArray(list) && list.length > 0) {
					const formattedList = list.map(item => ({
						// 页面期望的字段：phone, name, plateNumber, remainingTimes
						phone: item.phone || '',
						name: item.userName || item.name || '',
						plateNumber: item.car || item.plateNumber || '',
						remainingTimes: item.ciShu || item.remainingTimes || 0,
						// 保留原始字段以便后续操作
						_raw: item,
						id: item.id
					}));
					
					// 根据是否是搜索模式分别处理数据存储
					if (isSearching) {
						// 搜索模式：数据只保存到searchResult
						if (isFirstPage) {
							this.searchResult = formattedList;
						} else {
							this.searchResult = [...this.searchResult, ...formattedList];
						}
					} else {
						// 非搜索模式：数据保存到cardList
						if (isFirstPage) {
							this.cardList = formattedList;
						} else {
							this.cardList = [...this.cardList, ...formattedList];
						}
						// 同时更新searchResult以确保无搜索时显示一致
						this.searchResult = this.cardList;
					}
					
					// 判断是否还有更多数据
					// 策略1: 如果有total，则根据total判断
					// 策略2: 否则根据返回的数据量是否等于请求的pageSize判断
					const currentListLength = isSearching ? this.searchResult.length : this.cardList.length;
					if (total > 0) {
						this.hasMore = currentListLength < total;
						console.log('根据总数据量判断是否还有更多数据:', this.hasMore);
					} else {
						// 如果返回的数据量小于请求的pageSize，说明没有更多数据了
						this.hasMore = list.length === requestParams.pageSize;
						console.log('根据返回数据量判断是否还有更多数据:', this.hasMore);
					}
				} else {
					// 空结果处理
					if (isFirstPage) {
						if (isSearching) {
							this.searchResult = [];
							// 当搜索时没有找到结果，显示提示
							if (res && res.data && res.data.total === 0) {
								uni.showToast({
									title: '该会员不存在',
									icon: 'none',
									duration: 2000
								});
							}
						} else {
							this.cardList = [];
						}
					}
					// 没有更多数据了
					this.hasMore = false;
					if (res && Object.keys(res).length) {
						// 如果服务器返回但未包含记录且不是空搜索结果的情况，提示信息
						if (!(res && res.data && res.data.total === 0 && isSearching)) {
							this.errorMsg = '服务器返回但未包含会员记录';
							console.warn('Unexpected response from getMembers:', res);
						}
					}
		}} catch (err) {
				console.error('fetchMembers error:', err);
				this.errorMsg = err && err.message ? err.message : '请求失败';
				// 出错时将页码回退
				if (!isFirstPage) {
					this.currentPage--;
					console.log('请求失败，页码回退到:', this.currentPage);
				}
			} finally {
				// 清除加载状态
				this.loading = false;
				this.loadingMore = false;
			}
			},
			async handleSearch() {
				// 重置页码到第1页
				this.currentPage = 1;
				const keyword = this.searchKeyword.trim();
				console.log('执行搜索，关键词:', keyword);
				
				if (!keyword) {
					// 若搜索关键词为空，重置搜索结果为全部数据
					this.searchResult = this.cardList;
					return;
				}

				try {
					// 显示搜索中提示
					uni.showLoading({
						title: '搜索中...',
						mask: false
					});
					
					// 使用原有的fetchMembers方法进行搜索
					// 传递keyword参数会触发搜索模式，数据会单独保存到searchResult
					await this.fetchMembers({
						pageNum: 1, // 搜索时总是从第一页开始
						pageSize: this.pageSize,
						keyword: keyword // 将搜索关键词传递给后端
					});
				} catch (error) {
					console.error('搜索请求失败：', error);
					uni.showToast({
						title: '搜索失败，请重试',
						icon: 'none'
					});
				} finally {
					// 无论搜索成功与否，都关闭加载提示
					uni.hideLoading();
				}
			},
			handleLoadMore() {
				// 确保在任何情况下，只有当可以加载更多数据时才执行操作
				// 防止重复加载和无效请求
				if (this.loading || this.loadingMore || !this.hasMore) {
					console.log('不执行加载操作: 正在加载或没有更多数据');
					return;
				}
				
				// 增加页码
				this.currentPage++;
				console.log('开始加载第', this.currentPage, '页数据');
				
				// 加载更多数据，根据是否有搜索关键词决定是否传递keyword参数
				const loadMoreParams = {
					pageNum: this.currentPage, // 明确传递递增后的页码
					pageSize: this.pageSize
				};
				
				// 如果当前是搜索模式，传递搜索关键词
				if (this.searchKeyword.trim()) {
					loadMoreParams.keyword = this.searchKeyword;
				}
				
				this.fetchMembers(loadMoreParams);
			},
			handleMore(item) {
				uni.showActionSheet({
					itemList: ['查看详情', '编辑信息', '删除卡片'],
					success: (res) => {
						if (res.tapIndex === 0) {
							uni.showToast({
								title: '查看详情',
								icon: 'none'
							});
						} else if (res.tapIndex === 1) {
							uni.showToast({
								title: '编辑信息',
								icon: 'none'
							});
						} else if (res.tapIndex === 2) {
							uni.showModal({
								title: '确认删除',
								content: '确定要删除这张会员卡吗？',
								success: (res) => {
									if (res.confirm) {
										uni.showToast({
											title: '删除成功',
											icon: 'success'
										});
									}
								}
							});
						}
					}
				});
			},
			handleRecharge(item) {
				// 设置当前要充值的会员卡
				this.currentRechargeItem = item;
				// 重置充值表单
				this.rechargeForm = {
					amount: '',
					times: '',
					validity: '',
					remark: '',
					giftItems: []
				};
				// 显示充值对话框
				this.rechargeDialogVisible = true;
			},
			handleRechargeConfirm() {
				// 验证表单
				if (!this.rechargeForm.amount && !this.rechargeForm.times) {
					uni.showToast({
						title: '请输入充值金额或次数',
						icon: 'none'
					});
					return;
				}
				
				// 显示加载状态
				uni.showLoading({ title: '充值中...' });
				
				// 调用后端充值接口
				recharge(this.currentRechargeItem.id, this.rechargeForm)
					.then(res => {
						console.log('充值成功:', res);
						// 如果有充值次数，更新会员卡剩余次数
						if (this.rechargeForm.times) {
							const times = parseInt(this.rechargeForm.times);
							if (!isNaN(times) && times > 0) {
								this.currentRechargeItem.remainingTimes += times;
							}
						}
						// 显示成功提示
						uni.showToast({
							title: '充值成功',
							icon: 'success'
						});
						// 关闭对话框
						this.rechargeDialogVisible = false;
					})
					.catch(err => {
						console.error('充值失败:', err);
						// 显示错误提示
						uni.showToast({
							title: err.message || '充值失败，请重试',
							icon: 'none',
							duration: 2000
						});
					})
					.finally(() => {
						// 隐藏加载提示
						uni.hideLoading();
					});
			},
			handleRechargeCancel() {
				// 关闭充值对话框
				this.rechargeDialogVisible = false;
			},
			addGiftItem() {
				// 添加赠送项目
				uni.showToast({
					title: '添加赠送项目功能开发中',
					icon: 'none'
				});
			},
			handleSwipeCard(item) {
					// 设置当前要划卡的会员卡
					this.currentSwipeCardItem = item;
					// 重置划卡表单
					this.swipeCardForm = {
						remark: '',
						imagePath: null
					};
					// 显示划卡对话框
					this.swipeCardDialogVisible = true;
				},
				
				/**
				 * 处理图片选择（不立即上传，只存储路径）
				 */
				async handleUploadImage() {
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
						
						if (filePath) {
							// 存储图片路径，等待点击确定时一起上传
							this.swipeCardForm.imagePath = filePath;
							uni.showToast({
								title: '拍照成功',
								icon: 'success'
							});
						} else {
							uni.showToast({ 
								title: '未获取到照片', 
								icon: 'none' 
							});
						}
					} catch (error) {
						console.error('拍照失败:', error);
						uni.showToast({
							title: error.message || '拍照失败，请重试',
							icon: 'none',
							duration: 2000
						});
					}
				},
				
				/**
				 * 确认划卡（包含图片上传）
			 */
				async handleSwipeCardConfirm() {
					if (!this.currentSwipeCardItem) return;
					
					try {
						// 显示加载状态
						uni.showLoading({ title: '处理中...' });
						
						let imageUrl = null;
						
						// 如果有图片，先上传图片
						if (this.swipeCardForm.imagePath) {
							// 调用后端文件上传接口
							const uploadUrl = `${BASE_URL || ''}/api/uploadFile`;
							
							const uploadRes = await new Promise((resolve, reject) => {
								uni.uploadFile({
									url: uploadUrl,
									filePath: this.swipeCardForm.imagePath,
									name: 'file', // 后端接收文件的字段名
									success: resolve,
									fail: reject
								});
							});
							
							// 处理上传结果
							try {
								const result = JSON.parse(uploadRes.data);
								if (result.code === 1 || result.success) {
									// 获取图片URL
									imageUrl = result.data || null;
								}
							} catch (parseError) {
								console.error('解析上传结果失败:', parseError);
							}
						}
						
						// 调用后端划卡接口，传递备注和图片信息
						await swipeCard(this.currentSwipeCardItem.id, {
							remark: this.swipeCardForm.remark,
							imageUrl: imageUrl
						});
						
						// 更新前端数据
						this.currentSwipeCardItem.remainingTimes--;
						if (this.currentSwipeCardItem.remainingTimes < 0) {
							this.currentSwipeCardItem.remainingTimes = 0;
						}
						
						// 显示成功提示
						uni.showToast({
							title: '划卡成功',
							icon: 'success'
						});
						
						// 关闭对话框
						this.swipeCardDialogVisible = false;
					} catch (error) {
						console.error('划卡失败:', error);
						// 显示错误提示
						uni.showToast({
							title: error.message || '划卡失败，请重试',
							icon: 'none',
							duration: 2000
						});
					} finally {
						// 隐藏加载提示
						uni.hideLoading();
					}
				},
				
				/**
				 * 移除已选择的图片
				 */
				handleRemoveImage() {
					this.swipeCardForm.imagePath = null;
				},

				/**
				 * 取消划卡
				 */
				handleSwipeCardCancel() {
					// 关闭划卡对话框
					this.swipeCardDialogVisible = false;
					// 清空表单
					this.swipeCardForm.remark = '';
					this.swipeCardForm.imagePath = null;
				}
		}
	}
</script>

<style scoped>
	.container {
	min-height: 100vh;
	display: flex;
	flex-direction: column;
	background: linear-gradient(180deg, #87CEEB 0%, #4682B4 100%);
	padding-bottom: 120rpx; /* 增加底部内边距，确保内容不被底部导航遮挡 */
	padding-top: var(--status-bar-height, 0); /* 适配状态栏高度 */
}

	.search-section {
		display: flex;
		align-items: center;
		gap: 20rpx;
		padding: 30rpx;
		background-color: transparent;
	}

	.search-bar {
		flex: 1;
		display: flex;
		align-items: center;
		background-color: #FFFFFF;
		border-radius: 10rpx;
		padding: 20rpx;
	}

	.search-icon {
		font-size: 32rpx;
		margin-right: 15rpx;
	}

	.search-input {
		flex: 1;
		font-size: 28rpx;
	}

	.search-btn {
		background-color: #1890FF;
		color: #FFFFFF;
		border: none;
		border-radius: 10rpx;
		padding: 20rpx 30rpx;
		font-size: 28rpx;
	}

	.card-list {
		height: calc(100vh);
		padding: 0 20rpx;
		  /* 新增以下样式限制宽度并居中 */
		max-width: 97%; /* 根据屏幕宽度调整，限制最大宽度 */
		margin: 0 auto; /* 水平居中，避免拉伸过宽 */
		box-sizing: border-box; /* 确保padding不增加总宽度 */
	}

	.card-item {
		position: relative;
		background: linear-gradient(135deg, #1890FF 0%, #096DD9 100%);
		border-radius: 20rpx;
		padding: 30rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.15);
	}

	.user-info {
		margin-bottom: 20rpx;
	}

	.phone-name {
		display: block;
		font-size: 32rpx;
		font-weight: bold;
		color: #FFFFFF;
		margin-bottom: 15rpx;
	}

	.plate-tag {
		display: inline-block;
		background-color: rgba(255, 255, 255, 0.3);
		border-radius: 8rpx;
		padding: 8rpx 16rpx;
	}

	.plate-text {
		font-size: 24rpx;
		color: #FFFFFF;
		font-weight: 500;
	}

	.remaining-info {
		margin-bottom: 25rpx;
	}

	.remaining-text {
		font-size: 28rpx;
		color: #FFFFFF;
	}

	.action-buttons {
			display: flex;
			gap: 15rpx;
		}
		
		/* 对话框样式 */
		.dialog-overlay {
			position: fixed;
			top: 0;
			left: 0;
			right: 0;
			bottom: 0;
			background-color: rgba(0, 0, 0, 0.5);
			display: flex;
			align-items: center;
			justify-content: center;
			z-index: 999;
		}
		
		.dialog-content {
			background-color: #FFFFFF;
			border-radius: 20rpx;
			width: 80%;
			max-width: 600rpx;
		}
		
		.dialog-header {
			padding: 30rpx;
			border-bottom: 1rpx solid #EEEEEE;
			text-align: center;
		}
		
		.dialog-title {
			font-size: 36rpx;
			font-weight: bold;
			color: #333333;
		}
		
		.dialog-body {
			padding: 30rpx;
		}
		
		.input-group {
		display: flex;
		align-items: center;
		margin-bottom: 30rpx;
	}

	.input-field {
		flex: 1;
		border: 1rpx solid #DDDDDD;
		border-radius: 10rpx;
		padding: 20rpx;
		font-size: 28rpx;
	}

	.camera-icon {
		margin-left: 20rpx;
		width: 80rpx;
		height: 80rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		background-color: #F5F5F5;
		border-radius: 10rpx;
		font-size: 40rpx;
	}

	/* 图片预览样式 */
	.image-preview-container {
		position: relative;
		width: 100%;
		height: 300rpx;
		background: #f5f5f5;
		border-radius: 10rpx;
		overflow: hidden;
		margin-bottom: 30rpx;
	}

	.preview-image {
		width: 100%;
		height: 100%;
	}

	.remove-image-btn {
		position: absolute;
		top: 20rpx;
		right: 20rpx;
		width: 60rpx;
		height: 60rpx;
		background: rgba(0, 0, 0, 0.5);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.remove-image-btn text {
		color: #FFFFFF;
		font-size: 36rpx;
	}
		
		.collaborator-section {
			display: flex;
			align-items: center;
			justify-content: center;
			margin-bottom: 20rpx;
		}
		
		.collaborator-label {
			font-size: 30rpx;
			color: #1890FF;
		}
		
		.dropdown-icon {
			margin-left: 10rpx;
			font-size: 24rpx;
			color: #1890FF;
		}
		
		.dialog-footer {
			display: flex;
			border-top: 1rpx solid #EEEEEE;
		}
		
		.cancel-btn,
		.confirm-btn {
			flex: 1;
			height: 88rpx;
			line-height: 88rpx;
			font-size: 32rpx;
			border: none;
			background: none;
		}
		
		.cancel-btn {
			color: #666666;
			border-right: 1rpx solid #EEEEEE;
		}
		
		.confirm-btn {
			color: #1890FF;
		}

	.action-btn {
		flex: 1;
		height: 70rpx;
		line-height: 70rpx;
		border-radius: 35rpx;
		font-size: 28rpx;
		font-weight: 500;
		border: none;
		color: #FFFFFF;
		text-align: center;
	}

	.more-btn {
		background-color: rgba(255, 255, 255, 0.25);
	}

	.recharge-btn {
		background-color: rgba(255, 255, 255, 0.35);
	}

	.swipe-btn {
		background-color: rgba(255, 255, 255, 0.45);
	}

	.action-btn:active {
		opacity: 0.8;
	}

	.card-type-badge {
		position: absolute;
		right: 30rpx;
		top: 30rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
	}

	.star-icon {
		width: 70rpx;
		height: 70rpx;
		background-color: rgba(135, 206, 235, 0.3);
		border: 2rpx solid rgba(255, 255, 255, 0.6);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 8rpx;
		position: relative;
	}

	.star-text {
		font-size: 36rpx;
		color: #FFFFFF;
		line-height: 1;
	}

	.card-type-text {
		font-size: 20rpx;
		color: #FFFFFF;
		font-weight: 500;
		text-align: center;
	}

	.empty-state {
		display: flex;
		justify-content: center;
		align-items: center;
		padding: 100rpx 0;
	}

	.empty-text {
		font-size: 28rpx;
		color: rgba(255, 255, 255, 0.8);
	}
	
	/* 加载更多样式 */
	.loading-more {
		padding: 30rpx 0;
		text-align: center;
	}
	
	.loading-text {
		font-size: 28rpx;
		color: rgba(255, 255, 255, 0.8);
	}
	
	/* 没有更多数据样式 */
	.no-more {
		padding: 30rpx 0;
		text-align: center;
	}
	
	.no-more-text {
		font-size: 28rpx;
		color: rgba(255, 255, 255, 0.8);
	}
	
	/* 充值对话框样式 */
	.recharge-dialog-overlay {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		justify-content: center;
		align-items: center;
		z-index: 999;
	}
	
	.recharge-dialog {
		width: 80%;
		background-color: #FFFFFF;
		border-radius: 20rpx;
		overflow: hidden;
	}
	
	.dialog-header {
		padding: 30rpx;
		text-align: center;
		border-bottom: 1rpx solid #EEEEEE;
	}
	
	.dialog-title {
		font-size: 36rpx;
		font-weight: bold;
		color: #333333;
	}
	
	.dialog-content {
		padding: 30rpx;
	}
	
	.plate-info {
		margin-bottom: 30rpx;
		text-align: center;
	}
	
	.plate-label {
		font-size: 28rpx;
		color: #666666;
	}
	
	.plate-value {
		font-size: 32rpx;
		font-weight: bold;
		color: #1890FF;
		margin-left: 10rpx;
	}
	
	.input-group {
		margin-bottom: 25rpx;
	}
	
	.input-label {
		display: block;
		font-size: 28rpx;
		color: #666666;
		margin-bottom: 10rpx;
	}
	
	.input-field {
		width: 100%;
		height: 80rpx;
		border: 1rpx solid #DDDDDD;
		border-radius: 10rpx;
		padding: 0 20rpx;
		font-size: 28rpx;
		box-sizing: border-box;
	}
	
	.gift-section {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}
	
	.gift-label {
		font-size: 28rpx;
		color: #666666;
	}
	
	.gift-add-btn {
		background-color: #1890FF;
		color: #FFFFFF;
		border: none;
		border-radius: 50rpx;
		padding: 15rpx 30rpx;
		font-size: 26rpx;
		min-width: 120rpx;
	}
	
	.dialog-footer {
		display: flex;
		border-top: 1rpx solid #EEEEEE;
	}
	
	.cancel-btn,
	.confirm-btn {
		flex: 1;
		height: 90rpx;
		line-height: 90rpx;
		border: none;
		font-size: 32rpx;
	}
	
	.cancel-btn {
		background-color: #FFFFFF;
		color: #666666;
		border-right: 1rpx solid #EEEEEE;
	}
	
	.confirm-btn {
		background-color: #FFFFFF;
		color: #1890FF;
	}
</style>

