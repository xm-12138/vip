<template>
	<view class="container">
		<!-- 搜索栏 -->
		<view class="search-section">
			<view class="search-bar">
				<text class="search-icon">🔍</text>
				<input 
					class="search-input" 
					placeholder="搜索会员导入已有会员信息" 
					v-model="searchKeyword"
				/>
			</view>
			<button class="select-btn" @click="selectMember">选择会员</button>
		</view>

		<!-- 表单区域 -->
		<view class="form-container">
			<!-- 用户姓名 -->
			<view class="form-item">
				<text class="label">用户姓名</text>
				<input 
					class="input" 
					placeholder="请输入用户姓名" 
					v-model="formData.userName"
				/>
			</view>

			<!-- 手机号 -->
			<view class="form-item">
				<text class="label">手机号</text>
				<input 
					class="input" 
					placeholder="请输入手机号" 
					type="tel"
					v-model="formData.phoneNumber"
				/>
			</view>

			<!-- 车牌号 -->
			<view class="form-item">
				<view class="label-row">
					<text class="label">车牌号 1</text>
					<view class="label-right">
						<text class="icon-btn" @click="handleScanPlate">📷</text>
						<button class="add-btn" @click="addLicensePlate">添加</button>
					</view>
				</view>
				<input 
					class="input" 
					placeholder="请输入车牌号" 
					v-model="formData.licensePlate1"
					@focus="showNumberPlate = true"
					@click="showNumberPlate = true"
					readonly
				/>
			</view>
			
			<!-- 车牌号键盘组件 -->
			<license-plate-keyboard
				:show="showNumberPlate"
				:value="formData.licensePlate1"
				@input="onLicensePlateInput"
				@confirm="onLicensePlateConfirm"
				@close="onNumberPlateClose"
			/>

			<!-- 会员类型 -->
			<view class="form-item">
				<text class="label">会员类型</text>
				<view class="radio-group">
					<view 
						class="radio-item" 
						v-for="(type, index) in memberTypes" 
						:key="index"
						@click="selectMemberType(type.value)"
					>
						<view class="radio" :class="{ active: formData.memberType === type.value }">
							<text v-if="formData.memberType === type.value" class="radio-check">✓</text>
						</view>
						<text class="radio-label">{{ type.label }}</text>
					</view>
				</view>
			</view>

			<!-- 开卡金额 -->
			<view class="form-item">
				<text class="label">开卡金额</text>
				<input 
					class="input" 
					placeholder="请输入开卡金额" 
					type="number"
					v-model="formData.cardAmount"
				/>
			</view>

			<!-- 洗车次数 -->
			<view class="form-item">
				<text class="label">洗车次数</text>
				<input 
					class="input" 
					placeholder="请输入洗车次数" 
					type="number"
					v-model="formData.washCount"
				/>
			</view>

			<!-- 赠送项目 -->
			<view class="form-item">
				<view class="label-row">
					<text class="label">赠送项目</text>
					<text class="label-hint">不需要,则不添加</text>
					<button class="add-btn" @click="addGiftItem">添加</button>
				</view>
			</view>

			<!-- 用户折扣 -->
			<view class="form-item">
				<view class="label-row">
					<text class="label">用户折扣</text>
					<view class="input-with-suffix">
						<input 
							class="input" 
							placeholder="请输入(1-10之间数字),不输入为无折扣" 
							type="number"
							v-model="formData.discount"
						/>
						<text class="suffix">折</text>
					</view>
				</view>
			</view>

			<!-- 有效期 -->
			<view class="form-item">
				<view class="label-row">
					<text class="label">有效期</text>
					<text class="label-hint">不填写则为永久有效</text>
					<picker mode="date" @change="onValidityPeriodChange">
						<view class="picker-view">
							<text v-if="formData.validityPeriod" class="picker-text">{{ formData.validityPeriod }}</text>
							<text v-else class="picker-placeholder">选择日期</text>
							<text class="arrow-icon">›</text>
						</view>
					</picker>
				</view>
			</view>

			<!-- 备注信息 -->
			<view class="form-item">
				<text class="label">备注信息</text>
				<textarea 
					class="textarea" 
					placeholder="请输入开卡备注信息" 
					v-model="formData.remarks"
				/>
			</view>
		</view>

		<!-- 底部按钮 -->
		<view class="bottom-btn-wrapper">
			<button class="submit-btn" @click="submitForm">立即添加</button>
		</view>
	</view>
</template>

<script>
	// 引入车牌号键盘组件
	import LicensePlateKeyboard from '@/components/license-plate-keyboard/index.vue'
import { recognizePlate } from '../../api/ocr.js'
import { createMember } from '../../api/member.js'

	export default {
		components: {
			'license-plate-keyboard': LicensePlateKeyboard
		},
		data() {
			return {
				searchKeyword: '',
				showNumberPlate: false, // 控制车牌号键盘显示
				loading: false, // 加载状态
				memberTypes: [
					{ label: '计次卡', value: 1 },
					{ label: '年卡', value: 2 },
					{ label: '储值卡', value: 3 },
					{ label: '套餐卡', value: 4 }
				],
				formData: {
					userName: '',
					phoneNumber: '',
					licensePlate1: '',
					memberType: 1,
					cardAmount: '',
					washCount: '',
					discount: '',
					validityPeriod: '',
					remarks: ''
				}
			}
		},
		onLoad() {

		},
		methods: {
			selectMember() {
				uni.showToast({
					title: '选择会员功能',
					icon: 'none'
				});
			},
			addLicensePlate() {
				uni.showToast({
					title: '添加车牌号',
					icon: 'none'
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

					// 5. 识别成功，填充到表单
					this.formData.licensePlate1 = plateNumber;
					uni.showToast({
						title: '识别成功',
						icon: 'success'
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
			onLicensePlateInput(value) {
				// 车牌号输入回调
				this.formData.licensePlate1 = value || '';
			},
			onLicensePlateConfirm(value) {
				// 车牌号确认回调
				this.formData.licensePlate1 = value || '';
				this.showNumberPlate = false;
			},
			onNumberPlateClose() {
				// 关闭车牌号键盘
				this.showNumberPlate = false;
			},
			selectMemberType(value) {
				this.formData.memberType = value;
			},
			addGiftItem() {
				uni.showToast({
					title: '添加赠送项目',
					icon: 'none'
				});
			},
			onValidityPeriodChange(e) {
				this.formData.validityPeriod = e.detail.value;
			},
			async submitForm() {
				// 表单验证
				if (!this.formData.userName) {
					uni.showToast({
						title: '请输入用户姓名',
						icon: 'none'
					});
					return;
				}
				if (!this.formData.phoneNumber) {
					uni.showToast({
						title: '请输入手机号',
						icon: 'none'
					});
					return;
				}
				
				// 手机号格式验证
				const phoneRegex = /^1[3-9]\d{9}$/;
				if (!phoneRegex.test(this.formData.phoneNumber)) {
					uni.showToast({
						title: '手机号格式不正确',
						icon: 'none'
					});
					return;
				}
				
				try {
					// 设置加载状态
					this.loading = true;
					
					// 准备提交数据
					const submitData = {
						userName: this.formData.userName.trim(),
						phone: this.formData.phoneNumber.trim(),
						car: this.formData.licensePlate1.trim(),
						cardType: this.formData.memberType,
						money: this.formData.cardAmount ? Number(this.formData.cardAmount) : 0,
						ciShu: this.formData.washCount ? Number(this.formData.washCount) : 0,
						discount: this.formData.discount ? Number(this.formData.discount) : 10,
						validityDate: this.formData.validityPeriod || null,
						remark: this.formData.remarks.trim() || null
					};
					
					console.log('提交会员开卡数据:', submitData);
					
					// 调用后端API
					const result = await createMember(submitData);
					console.log('开卡请求返回结果:', result);
					
					// 显示成功提示
				uni.showToast({
					title: '开卡成功',
					icon: 'success'
				});
				
				// 延迟跳转到会员列表页
				setTimeout(() => {
					uni.navigateTo({
						url: '/pages/member-list/index'
					});
				}, 1500);
					
				} catch (error) {
					console.error('开卡失败:', error);
					// 显示错误提示
					uni.showToast({
						title: error.message || '开卡失败，请重试',
						icon: 'none',
						duration: 2000
					});
				} finally {
					// 关闭加载状态
					this.loading = false;
				}
			}
			}
		}
	
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #F5F5F5;
		padding-bottom: 120rpx;
	}

	.search-section {
		display: flex;
		align-items: center;
		gap: 20rpx;
		padding: 30rpx;
		background-color: #FFFFFF;
		margin-bottom: 20rpx;
	}

	.search-bar {
		flex: 1;
		display: flex;
		align-items: center;
		background-color: #F5F5F5;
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

	.select-btn {
		background-color: #1890FF;
		color: #FFFFFF;
		border: none;
		border-radius: 10rpx;
		padding: 20rpx 30rpx;
		font-size: 28rpx;
	}

	.form-container {
		background-color: #FFFFFF;
		padding: 30rpx;
	}

	.form-item {
		margin-bottom: 40rpx;
	}

	.label {
		font-size: 28rpx;
		color: #333333;
		margin-bottom: 20rpx;
		display: block;
	}

	.label-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 20rpx;
	}

	.label-hint {
		font-size: 24rpx;
		color: #999999;
		margin-left: auto;
		margin-right: 20rpx;
	}

	.label-right {
		display: flex;
		align-items: center;
		gap: 15rpx;
	}

	.icon-btn {
		font-size: 32rpx;
	}

	.add-btn {
		background-color: #1890FF;
		color: #FFFFFF;
		border: none;
		border-radius: 8rpx;
		padding: 10rpx 20rpx;
		font-size: 24rpx;
		line-height: 1;
	}

	.input {
		width: 100%;
		height: 80rpx;
		background-color: #F5F5F5;
		border-radius: 10rpx;
		padding: 0 20rpx;
		font-size: 28rpx;
		box-sizing: border-box;
	}

	.input-with-suffix {
		display: flex;
		align-items: center;
		width: 100%;
		background-color: #F5F5F5;
		border-radius: 10rpx;
		padding-right: 20rpx;
	}

	.input-with-suffix .input {
		flex: 1;
		background-color: transparent;
		padding-right: 10rpx;
	}

	.suffix {
		font-size: 28rpx;
		color: #333333;
	}

	.arrow-icon {
		font-size: 40rpx;
		color: #999999;
		margin-left: 10rpx;
	}

	.picker-view {
		display: flex;
		align-items: center;
		margin-left: 10rpx;
	}

	.picker-text {
		font-size: 28rpx;
		color: #333333;
		margin-right: 10rpx;
	}

	.picker-placeholder {
		font-size: 28rpx;
		color: #999999;
		margin-right: 10rpx;
	}

	.textarea {
		width: 100%;
		min-height: 150rpx;
		background-color: #F5F5F5;
		border-radius: 10rpx;
		padding: 20rpx;
		font-size: 28rpx;
		box-sizing: border-box;
	}

	.radio-group {
		display: flex;
		gap: 30rpx;
		flex-wrap: wrap;
	}

	.radio-item {
		display: flex;
		align-items: center;
		gap: 10rpx;
	}

	.radio {
		width: 36rpx;
		height: 36rpx;
		border: 2rpx solid #DDDDDD;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		background-color: #FFFFFF;
	}

	.radio.active {
		border-color: #1890FF;
		background-color: #1890FF;
	}

	.radio-check {
		color: #FFFFFF;
		font-size: 24rpx;
		font-weight: bold;
	}

	.radio-label {
		font-size: 28rpx;
		color: #333333;
	}

	.bottom-btn-wrapper {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		padding: 20rpx 30rpx;
		background-color: #FFFFFF;
		box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.1);
	}

	.submit-btn {
		width: 100%;
		height: 88rpx;
		background-color: #1890FF;
		color: #FFFFFF;
		border: none;
		border-radius: 10rpx;
		font-size: 32rpx;
		font-weight: bold;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.submit-btn:active {
		opacity: 0.8;
	}

	/* 车牌号键盘组件样式 */
	/* 如果 vant-number-plate 组件需要自定义样式，可以在这里添加 */
</style>

