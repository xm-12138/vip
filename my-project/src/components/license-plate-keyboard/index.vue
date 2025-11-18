<template>
	<view class="keyboard-wrapper" v-if="show">
		<view class="mask" @click="closeKeyboard"></view>
		<view class="keyboard-container" @click.stop>
		<!-- 车牌号输入框 -->
		<view class="car_input_box">
			<view class="car_number_input">
				<view class="car_type">
					<view class="default_car" :class="{active_car : activeNum == '0'}"
						@click="chooseNumber(carNumber[0],'0')">
						<view v-show="carNumber[0]">
							{{carNumber[0]}}
						</view>
					</view>
					<view class="default_car default_car1" :class="{active_car: activeNum == '1'}"
						@click="chooseNumber(carNumber[1],'1')">
						<view v-show="carNumber[1]">
							{{carNumber[1]}}
						</view>
					</view>
					<view class="default_dot"></view>
					<view class="default_car" :class="{active_car:activeNum == '2'}"
						@click="chooseNumber(carNumber[2],'2')">
						<view v-show="carNumber[2]">
							{{carNumber[2]}}
						</view>
					</view>
					<view class="default_car" :class="{active_car : activeNum == '3'}"
						@click="chooseNumber(carNumber[3],'3')">
						<view v-show="carNumber[3]">
							{{carNumber[3]}}
						</view>
					</view>
					<view class="default_car" :class="{active_car : activeNum == '4'}"
						@click="chooseNumber(carNumber[4],'4')">
						<view v-show="carNumber[4]">
							{{carNumber[4]}}
						</view>
					</view>
					<view class="default_car" :class="{active_car : activeNum == '5'}"
						@click="chooseNumber(carNumber[5],'5')">
						<view v-show="carNumber[5]">
							{{carNumber[5]}}
						</view>
					</view>
					<view class="default_car" :class="{active_car : activeNum == '6'}"
						@click="chooseNumber(carNumber[6],'6')">
						<view v-show="carNumber[6]">
							{{carNumber[6]}}
						</view>
					</view>
					<view class="default_car"
						:class="{diabled_car:currentIndex != 1,active_car:activeNum == '7' && currentIndex == 1}"
						@click="chooseNumber(carNumber[7],'7')">
						<view v-show="carNumber[7]">
							{{carNumber[7]}}
						</view>
					</view>
				</view>
			</view>
			<view class="check_energy">
				<view>
					<text v-if="currentIndex == 1" class="checkbox-icon" @click="chooseIsNewEnergy">✓</text>
					<text v-else class="checkbox-unchecked" @click="chooseIsNewEnergy">○</text>
				</view>
				<view>新能源车牌号</view>
			</view>
			<view class="confirm_btn" @click="confirmSubmit">
				确认
			</view>
		</view>

		<!-- 键盘 -->
		<view class="keyboard-content">
			<!-- 省份键盘 -->
			<template v-if="provinceBoardShow">
				<view style="position: relative;">
					<view class="province-keyboard flex jus-center">
						<view class="td-nor color-333 province-td" v-for="(item,index) in provincesKeyList" :key="index"
							@click="provinceKeyClick(item,index)" hover-class="board-active" hover-start-time="0"
							hover-stay-time="80">
							<view class="province-font">
								{{item}}
							</view>
						</view>
					</view>
					<view class="province-keyboard flex jus-center">
						<view class="td-nor color-333 province-td" v-for="(item,index) in provincesKeyTwo" :key="index"
							@click="provinceKeyClick(item,index)" hover-class="board-active" hover-start-time="0"
							hover-stay-time="80">
							<view class="province-font">
								{{item}}
							</view>
						</view>
					</view>
					<view class="province-keyboard flex jus-center">
						<view class="td-nor color-333 province-td" v-for="(item,index) in provincesKeyThree"
							:key="index" @click="provinceKeyClick(item,index)" hover-class="board-active"
							hover-start-time="0" hover-stay-time="80">
							<view class="province-font">
								{{item}}
							</view>
						</view>
					</view>
					<view class="province-keyboard flex">
						<view class="td-nor color-333 province-td" v-for="(item,index) in provincesKeyFour" :key="index"
							@click="provinceKeyClick(item,index)" hover-class="board-active" hover-start-time="0"
							hover-stay-time="80">
							<view class="province-font">
								{{item}}
							</view>
						</view>
					</view>
					<view @click.stop="backspace" class="delete flex del-province">
						<text class="delete-icon">⌫</text>
					</view>
				</view>
			</template>
			<!--数字键盘-->
			<template v-if="!provinceBoardShow">
				<view class="number-keyboard flex between">
					<template>
						<view class="td td-num color-333" :class="numberIsDis ? 'board-active' : ''"
							v-for="(item,index) in numberKeyList" :key="index" @click="numberKeyClick(item,index)"
							:hover-class="numberIsDis ? '' : 'board-active'" hover-start-time="0" hover-stay-time="80">
							{{item}}
						</view>
					</template>
				</view>
			</template>
			<!--字母键盘-->
			<template v-if="!provinceBoardShow">
				<view class="english-keyboard flex between">
					<template>
						<view class="td td-num color-333" :class="englishIsDis ? 'board-active' : ''"
							v-for="(item,idx) in englishKeyOneList" :key="idx" @click="englishKeyClick(item,idx)"
							:hover-class="englishIsDis ? '' : 'board-active'" hover-start-time="0" hover-stay-time="80">
							{{item}}
						</view>
					</template>
				</view>
				<!-- 最后一行 -->
				<view class="english-keyboard flex between">
					<template>
						<view class="td td-num color-333" :class="englishIsDis ? 'board-active' : ''"
							v-for="(item,index) in englishKeyTwoList" :key="index" @click="englishKeyClick(item,index)"
							:hover-class="englishIsDis ? '' : 'board-active'" hover-start-time="0" hover-stay-time="80">
							{{item}}
						</view>
					</template>
 
					<!-- 挂字键 -->
					<template>
						<view @click="trailerFiledClick('澳')" class="td td-num color-333"
							:class="trailerFiledIsDis ? 'board-active' : ''"
							:hover-class="trailerFiledIsDis ? '' : 'board-active'" hover-start-time="0"
							hover-stay-time="80">澳</view>
						<view @click="trailerFiledClick('学')" class="td td-num color-333"
							:class="trailerFiledIsDis ? 'board-active' : ''"
							:hover-class="trailerFiledIsDis ? '' : 'board-active'" hover-start-time="0"
							hover-stay-time="80">学</view>
						<view @click="trailerFiledClick('挂')" class="td td-num color-333"
							:class="trailerFiledIsDis ? 'board-active' : ''"
							:hover-class="trailerFiledIsDis ? '' : 'board-active'" hover-start-time="0"
							hover-stay-time="80">挂</view>
						<view @click="trailerFiledClick('警')" class="td td-num color-333"
							:class="trailerFiledIsDis ? 'board-active' : ''"
							:hover-class="trailerFiledIsDis ? '' : 'board-active'" hover-start-time="0"
							hover-stay-time="80">警</view>
					</template>
					<view @click.stop="backspace" class="delete flex">
						<text class="delete-icon">⌫</text>
					</view>
				</view>
			</template>
		</view>
		</view>
	</view>
</template>

<script>
	// 引入车牌验证工具类
	import LicensePlateValidator from './license-plate-validator.js';

export default {
		name: "LicensePlateKeyboard",
		props: {
			show: {
				type: Boolean,
				default: false
			},
			value: {
				type: String,
				default: ''
			}
		},
		data() {
			return {
				current: 0,
				carNumber: [],
				currentIndex: 0,
				provincesKeyList: '京津冀晋蒙辽吉黑',
				provincesKeyTwo: '沪苏浙皖闽赣鲁豫',
				provincesKeyThree: '鄂湘粤桂琼渝川贵',
				provincesKeyFour: '云藏陕甘青宁新',
				provinceBoardShow: true, // 省键盘
				numberKeyList: '1234567890',
				numberIsDis: true, // 输入键盘不可点击 true为不可点击
				englishIsDis: false, // 字母键盘可点击
				englishKeyOneList: 'ABCDEFGHJKLMNPQRSTUV',
				englishKeyTwoList: 'WXYZ',
				trailerFiledIsDis: true, // 挂字禁用
				activeNum: '0',
				isClickCarNum: false,
				isCheckEnergy: false,
			};
		},
		watch: {
			show(newVal) {
				if (newVal) {
					// 只在首次显示时初始化，如果已经有输入内容，则根据当前位置设置键盘
					if (this.carNumber.length === 0) {
						this.initCarNumber();
					} else {
						// 有内容时，根据当前位置设置键盘
						this.switchToNextPosition();
					}
				}
			},
			value: {
				handler(newVal) {
					// 只在组件显示且值发生变化时更新（避免在输入过程中被重置）
					if (this.show && newVal !== undefined && newVal !== this.carNumber.join('')) {
						// 如果是从外部设置的值，才重新初始化
						const currentPlate = this.carNumber.join('');
						if (newVal !== currentPlate) {
							this.initCarNumber();
						}
					}
				},
				immediate: false
			},
			'carNumber.length': {
				handler(newVal, oldValue) {
					this.setTrailerKeyboardDis()
				},
				deep: true
			}
		},
		methods: {
			initCarNumber() {
				// 初始化车牌号
				if (this.value) {
					this.carNumber = this.value.split('');
					this.current = this.carNumber.length;
					this.activeNum = String(this.current);
				} else {
					this.carNumber = [];
					this.current = 0;
					this.activeNum = '0';
				}
				// 根据当前位置设置键盘，而不是总是显示省份键盘
				this.switchToNextPosition();
				this.setTrailerKeyboardDis();
			},
			//  确定按钮
			confirmSubmit() {
				// //普通车车牌校验
				// const carCardP =
				// 	/^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领A-Z]{1}[A-Z]{1}[A-HJ-NP-Z0-9]{4}[A-HJ-NP-Z0-9挂学警港澳]{1}$/;
				// //新能源车牌校验 - 更宽松的验证规则，支持7位和8位新能源车牌
				// const carCardD =
				// 	/^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领A-Z]{1}[A-Z]{1}(([0-9]{5}[DF]$)|([DF][A-HJ-NP-Z0-9][0-9]{4}$)|([0-9]{4}[A-HJ-NP-Z0-9][DF]$)|([DF][0-9]{5}[A-HJ-NP-Z0-9]$)|([A-HJ-NP-Z0-9]{4}[A-HJ-NP-Z0-9]$))/;
				
				
				/**
				 * 车牌号码校验工具
				 * 支持：普通燃油车、新能源汽车、特殊用途车牌（挂/学/警/港/澳）
				 */
				const LicensePlateValidator = {
				// 省份/地区简称（含使领馆）
				provinceCode: /[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领]/,
				// 发牌机关代号（字母，排除I、O）
				agencyCode: /[A-HJ-NP-Z]/,
				// 普通车牌序号（5位：数字+字母，排除I、O）
				normalSerial: /[A-HJ-NP-Z0-9]{5}/,
				// 新能源小型车序号（第1位为D/F，后5位为数字+字母）
				newEnergySmallSerial: /[DF][A-HJ-NP-Z0-9]{5}/,
				// 新能源大型车序号（前5位为数字+字母，最后1位为D/F）
				newEnergyLargeSerial: /[A-HJ-NP-Z0-9]{5}[DF]/,
				// 特殊用途标识（挂/学/警/港/澳，仅普通车牌最后一位可出现）
				specialMark: /[挂学警港澳]/,

				/**
				 * 校验普通燃油车牌（7位）
				 * 格式：省份+发牌机关+5位序号（最后一位可含特殊标识）
				 */
				isNormalPlate(plate) {
					const regex = new RegExp(
					`^${this.provinceCode.source}` +
					`${this.agencyCode.source}` +
					`([A-HJ-NP-Z0-9]{4}${this.specialMark.source}|${this.normalSerial.source})$`
					);
					return regex.test(plate);
				},

				/**
				 * 校验新能源车牌（8位）
				 * 格式：省份+发牌机关+6位序号（小型车第1位为D/F，大型车最后1位为D/F）
				 */
				isNewEnergyPlate(plate) {
					const regex = new RegExp(
					`^${this.provinceCode.source}` +
					`${this.agencyCode.source}` +
					`(${this.newEnergySmallSerial.source}|${this.newEnergyLargeSerial.source})$`
					);
					return regex.test(plate);
				},

				/**
				 * 综合校验：判断是否为有效车牌（普通+新能源）
				 */
				isValid(plate) {
					if (typeof plate !== 'string') return false;
					const trimmed = plate.trim();
					// 普通车牌7位，新能源8位
					if (![7, 8].includes(trimmed.length)) return false;
					return this.isNormalPlate(trimmed) || this.isNewEnergyPlate(trimmed);
				}
				};
				


				
				
					let carPlate = this.carNumber.join('')
				if (this.carNumber.length == 0) {
					uni.showToast({
						title: '请输入车牌号',
						icon: 'none',
						duration: 2000
					})
					return;
				}
				// 使用统一的车牌验证工具进行验证
				if (this.currentIndex == 0) {
					// 普通车模式
					if (!LicensePlateValidator.isNormalPlate(carPlate)) {
						console.log('普通车牌验证失败，车牌：', carPlate);
						uni.showToast({
							title: '车牌号输入有误',
							icon: 'none',
							duration: 2000
						})
						return;
					}
				} else {
					// 新能源模式
					// 新能源模式下既可以输入标准新能源车牌(8位)，也可以输入普通车牌(7位)
					if (!LicensePlateValidator.isValid(carPlate)) {
						console.log('新能源车牌验证失败，车牌：', carPlate);
						uni.showToast({
							title: '新能源车牌号输入有误',
							icon: 'none',
							duration: 2000
						})
						return;
					}
				}
				// 触发确认事件
				this.$emit('confirm', carPlate);
				this.$emit('input', carPlate);
			},
			// 点击车牌号输入框
			chooseNumber(item, active) {
				if (this.currentIndex == 0 && active == '7') {
					// 普通车牌 不让点击第八位
					return
				}
				
				// 设置当前选中的位置
				this.activeNum = active
				this.current = parseInt(active)
				this.isClickCarNum = true
				
				// 使用统一的键盘切换逻辑
				this.switchToNextPosition()
				this.setTrailerKeyboardDis()
			},
			// 点击新能源或者普通车
			chooseIsNewEnergy() {
				if (this.currentIndex == 1) {
					this.currentIndex = 0
					if (this.carNumber.length == 8) {
						this.carNumber.pop()
					}
				} else {
					this.currentIndex = 1
					if (this.carNumber.length == 7) {
						this.current = 7
						this.activeNum = '7'
					}
				}
				this.$forceUpdate()
			},
			// 省份键盘
			provinceKeyClick(val, index) {
				this.carNumber[0] = val
				this.current++
				// 先设置 activeNum
				this.activeNum = String(this.current)
				// 自动切换到下一个位置的键盘
				this.switchToNextPosition()
				this.setTrailerKeyboardDis()
				this.$forceUpdate()
				this.emitInput()
			},
			// 数字键盘
			numberKeyClick(val, idx) {
				if (this.numberIsDis) return
				if ((this.currentIndex == 0 && this.carNumber.length >= 7 && this.current >= 7) || (this.currentIndex ==
						1 && this.carNumber.length >= 8 && this.current >= 8)) {
					return
				}
				this.current++
				this.carNumber[this.current - 1] = val;
				// 先设置 activeNum
				this.activeNum = String(this.current)
				// 自动切换到下一个位置的键盘
				this.switchToNextPosition()
				this.setTrailerKeyboardDis()
				this.$forceUpdate()
				this.emitInput()
			},
			// 字母键盘
			englishKeyClick(val, idx) {
				if (this.englishIsDis) return
				if ((this.currentIndex == 0 && this.carNumber.length >= 7 && this.current >= 7) || (this.currentIndex ==
						1 && this.carNumber.length >= 8 && this.current >= 8)) {
					return
				}
				this.current++
				this.carNumber[this.current - 1] = val;
				// 先设置 activeNum
				this.activeNum = String(this.current)
				// 自动切换到下一个位置的键盘
				this.switchToNextPosition()
				this.setTrailerKeyboardDis()
				this.$forceUpdate()
				this.emitInput()
			},
			// 设置挂车键盘禁用（只能最后一个选择挂）
			setTrailerKeyboardDis() {
				if ((this.currentIndex == 0 && this.carNumber.length >= 6 && this.current >= 6) || (this.currentIndex ==
						1 && this.carNumber
						.length >= 7 && this.current >= 7)) {
					this.trailerFiledIsDis = false;
				} else {
					this.trailerFiledIsDis = true;
				}
			},
			// 点击挂字
			trailerFiledClick(val) {
				if (this.trailerFiledIsDis) return
				if ((this.currentIndex == 0 && this.carNumber.length >= 7 && this.current >= 7) || (this.currentIndex ==
						1 && this.carNumber.length >= 8 && this.current >= 8)) {
					return
				}
				this.current++
				this.carNumber[this.current - 1] = val;
				this.activeNum = String(this.current)
				// 挂字输入后不再自动切换（已经是最后一位）
				this.$forceUpdate()
				this.emitInput()
			},
			// 删除键
			backspace() {
				if (this.current <= 0) {
					// 如果已经在第一位，清空第一位
					if (this.carNumber[0]) {
						this.carNumber[0] = ''
						this.activeNum = '0'
						this.switchToNextPosition()
						this.$forceUpdate()
						this.emitInput()
					}
					return
				}
				
				// 删除当前字符
				this.carNumber[this.current - 1] = ''
				
				// 减少当前位置
				this.current--
				this.activeNum = String(this.current)
				
				// 更新挂字键盘状态
				if ((this.currentIndex == 0 && this.current <= 6) || (this.currentIndex == 1 && this.current <= 7)) {
					this.trailerFiledIsDis = true;
				} else {
					this.trailerFiledIsDis = false;
				}
				
				// 切换到正确的位置和键盘
				this.switchToNextPosition()
				this.$forceUpdate()
				this.emitInput()
			},
			// 切换到下一个位置
			switchToNextPosition() {
				// 判断是否已经输入完成
				const maxLength = this.currentIndex == 1 ? 8 : 7;
				if (this.current >= maxLength) {
					// 已经输入完成，不再切换，保持当前键盘状态
					return;
				}
				
				// 根据当前位置决定显示什么键盘
				// current 是下一个要输入的位置
				if (this.current == 0) {
					// 第一位：省份键盘
					this.provinceBoardShow = true;
					this.numberIsDis = true;
					this.englishIsDis = false;
				} else if (this.current == 1) {
					// 第二位：字母键盘（不能是数字）
					this.provinceBoardShow = false;
					this.numberIsDis = true;
					this.englishIsDis = false;
				} else {
					// 第三位及以后：数字和字母都可以
					this.provinceBoardShow = false;
					this.numberIsDis = false;
					this.englishIsDis = false;
				}
			},
			// 触发输入事件
			emitInput() {
				const plate = this.carNumber.join('');
				this.$emit('input', plate);
			},
			// 关闭键盘
			closeKeyboard() {
				this.$emit('close');
			}
		}
	}
</script>

<style scoped>
	.keyboard-wrapper {
		position: fixed;
		top: 0;
		bottom: 0;
		left: 0;
		right: 0;
		z-index: 999;
	}

	.mask {
		position: absolute;
		top: 0;
		bottom: 0;
		left: 0;
		right: 0;
		background-color: rgba(0, 0, 0, 0.5);
	}

	.keyboard-container {
		position: absolute;
		bottom: 0;
		left: 0;
		right: 0;
		z-index: 1000;
	}

	.car_input_box {
		width: 100%;
		background: #FFFFFF;
		padding: 30rpx;
		box-sizing: border-box;
		border-top-left-radius: 20rpx;
		border-top-right-radius: 20rpx;
	}

	.flex {
		display: flex;
	}

	.between {
		justify-content: space-between;
		align-items: center;
	}

	.color-333 {
		color: #333333;
	}

	.car_type {
		display: flex;
		justify-content: space-between;
		margin: 0 auto;
		width: 100%;
		align-items: center;
	}

	.default_car {
		width: 72rpx;
		height: 94rpx;
		background: #FFFFFF;
		border-radius: 4rpx;
		border: 2rpx solid rgba(0, 0, 0, 0.1);
		text-align: center;
		line-height: 94rpx;
		font-size: 40rpx;
		font-weight: bold;
		color: #333333;
	}

	.default_dot {
		width: 8rpx;
		height: 8rpx;
		background: #333333;
		margin: 0 4rpx;
	}

	.check_energy {
		font-size: 24rpx;
		font-family: PingFangSC-Regular, PingFang SC;
		font-weight: 400;
		color: #6D7278;
		display: flex;
		align-items: center;
		justify-content: flex-end;
		margin-top: 16rpx;
		gap: 8rpx;
	}

	.checkbox-icon {
		width: 32rpx;
		height: 32rpx;
		display: inline-block;
		text-align: center;
		line-height: 32rpx;
		color: #1890FF;
		font-size: 24rpx;
		font-weight: bold;
	}

	.checkbox-unchecked {
		width: 32rpx;
		height: 32rpx;
		display: inline-block;
		text-align: center;
		line-height: 32rpx;
		color: #999999;
		font-size: 24rpx;
	}

	.car_number_input {
		margin-top: 20rpx;
	}

	.confirm_btn {
		width: 100%;
		height: 92rpx;
		line-height: 92rpx;
		background: #1890FF;
		font-size: 32rpx;
		font-family: PingFangSC-Medium, PingFang SC;
		font-weight: 500;
		color: #FFFFFF;
		border-radius: 46rpx;
		margin-top: 40rpx;
		text-align: center;
	}

	.keyboard-content {
		width: 100%;
		height: 470rpx;
		box-sizing: border-box;
		background-color: rgba(205, 208, 212, 0.92);
		padding-top: 13rpx;
	}

	.td {
		font-family: "PingFangSC";
		font-size: 34rpx;
		color: #333333;
		font-weight: 500;
		margin: 12rpx 1rpx;
		background: #FCFCFE;
		box-shadow: 0rpx 2rpx 0rpx 0rpx #898A8D;
		border-radius: 9rpx;
		height: 84rpx;
		line-height: 84rpx;
		text-align: center;
		background-color: #fff;
	}

	.province-keyboard {
		margin: 0 5rpx;
		padding: 0 10rpx;
	}

	.number-keyboard {
		margin: 0 5rpx;
	}

	.board-active {
		box-shadow: 0 0 0 #e5e5e5;
		background: #e5e5e5;
	}

	.english-keyboard {
		margin: 0 5rpx;
		flex-wrap: wrap;
	}

	.td-num {
		flex: 0 1 9%;
	}

	.delete {
		width: 144rpx;
		height: 88rpx;
		text-align: center;
		background-color: #AAADB7;
		border-radius: 8rpx;
		justify-content: center;
		align-items: center;
		box-shadow: 0rpx 2rpx 0rpx 0rpx #898A8D;
	}

	.delete-icon {
		font-size: 40rpx;
		color: #FFFFFF;
		font-weight: bold;
	}

	.del-province {
		position: absolute;
		right: 28rpx;
		bottom: 13rpx;
		width: 64rpx;
		box-shadow: 0rpx 2rpx 0rpx 0rpx #898A8D;
		border-radius: 9rpx;
		font-family: "PingFangSC";
		font-size: 34rpx;
		color: #333333;
		font-weight: 500;
		background: #FCFCFE;
		box-shadow: 0rpx 2rpx 0rpx 0rpx #898A8D;
		border-radius: 9rpx;
		height: 84rpx;
		line-height: 84rpx;
		text-align: center;
		background: #AAADB7;
	}

	.jus-center {
		justify-content: center;
	}

	.diabled_car {
		background: #F5F5F5;
		border-radius: 4rpx;
		border: 2rpx solid rgba(0, 0, 0, 0.1);
	}

	.active_car {
		border-radius: 4rpx;
		border: 2rpx solid #375DE9;
	}

	.province-td {
		width: 12.5%;
	}

	.province-font {
		width: 64rpx;
		box-shadow: 0rpx 2rpx 0rpx 0rpx #898A8D;
		border-radius: 9rpx;
		font-family: PingFangSC-Regular, PingFang SC;
		font-size: 34rpx;
		color: #000;
		font-weight: 500;
		margin: 12rpx auto;
		box-shadow: 0rpx 2rpx 0rpx 0rpx #898A8D;
		border-radius: 9rpx;
		height: 84rpx;
		line-height: 84rpx;
		text-align: center;
		background-color: #fff;
	}
</style>

