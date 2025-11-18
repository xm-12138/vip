<template>
  <view class="login-container">
    <!-- 登录表单卡片 -->
    <view class="login-form">
      <!-- 标题 -->
      <view class="logo-container">
        <text class="logo-text">车鲁班服务系统</text>
        <text class="logo-subtitle">请登录您的账号</text>
      </view>
      
      <!-- 错误提示 -->
      <view v-if="loginError" class="error-message">
        <text class="error-icon">⚠️</text>
        <text>{{ loginError }}</text>
      </view>
      
      <view class="form-group" :class="{ 'error': errors.username }">
        <view class="input-wrapper">
          <text class="input-icon">👤</text>
          <input 
            v-model="loginForm.username" 
            type="text" 
            placeholder="请输入用户名"
            class="form-input"
            @focus="clearError('username')"
            @blur="validateField('username')"
          />
        </view>
        <text v-if="errors.username" class="error-text">{{ errors.username }}</text>
      </view>
      
      <view class="form-group" :class="{ 'error': errors.password }">
        <view class="input-wrapper">
          <text class="input-icon">🔒</text>
          <input 
            :type="showPassword ? 'text' : 'password'" 
            v-model="loginForm.password" 
            placeholder="请输入密码"
            class="form-input"
            @focus="clearError('password')"
            @blur="validateField('password')"
          />
          <text class="input-action" @tap="togglePasswordVisibility">
            {{ showPassword ? '🙈' : '👁️' }}
          </text>
        </view>
        <text v-if="errors.password" class="error-text">{{ errors.password }}</text>
      </view>
      
      <button 
        class="login-button" 
        :disabled="isLoading" 
        @click="handleLogin"
      >
        <text v-if="isLoading" class="loading-icon">⏳</text>
        {{ isLoading ? '登录中...' : '登录' }}
      </button>
      
      <!-- 测试账号提示 -->
      <view class="test-account">
        <text class="test-account-title">测试账号：</text>
        <view class="test-account-info">
          <text>用户名: admin</text>
          <text>密码: 123456</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { login } from '@/api/member.js';
import store from '@/store/index';

export default {
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      errors: {},
      loginError: '',
      isLoading: false,
      showPassword: false
    };
  },
  methods: {
    // 验证表单
    validateForm() {
      this.errors = {};
      let isValid = true;
      
      if (!this.loginForm.username.trim()) {
        this.errors.username = '请输入用户名';
        isValid = false;
      }
      
      if (!this.loginForm.password) {
        this.errors.password = '请输入密码';
        isValid = false;
      }
      
      return isValid;
    },
    
    // 清除单个字段的错误
    clearError(field) {
      if (this.errors[field]) {
        this.errors[field] = '';
      }
      this.loginError = '';
    },
    
    // 验证单个字段
    validateField(field) {
      if (field === 'username' && !this.loginForm.username.trim()) {
        this.errors.username = '请输入用户名';
      }
      if (field === 'password' && !this.loginForm.password) {
        this.errors.password = '请输入密码';
      }
    },
    
    // 切换密码可见性
    togglePasswordVisibility() {
      this.showPassword = !this.showPassword;
    },
    
    // 处理登录
    async handleLogin() {
      // 验证表单
      if (!this.validateForm()) {
        return;
      }
      
      try {
        this.isLoading = true;
        this.loginError = '';
        
        // 调用登录API
        const res = await login({
          username: this.loginForm.username.trim(),
          password: this.loginForm.password
        });
        
        // 登录成功处理
        if (res && (res.code === 1 || res.success)) {
          // 使用store保存登录状态和token
          const userInfo = res.data || {};
          store.user.setUserInfo(userInfo, userInfo.token || '');
          
          // 显示成功提示
          uni.showToast({
            title: '登录成功',
            icon: 'success'
          });
          
          // 延迟跳转，让用户看到成功提示
          setTimeout(() => {
            // 获取保存的重定向地址
            const redirectUrl = uni.getStorageSync('redirect_after_login');
            
            if (redirectUrl) {
              // 跳转到之前被拦截的页面
              uni.removeStorageSync('redirect_after_login');
              uni.redirectTo({
                url: redirectUrl
              });
            } else {
              // 跳转到会员列表页面
              uni.switchTab({
                url: '/pages/index/index'
              });
            }
          }, 1500);
        } else {
          throw new Error(res.msg || '登录失败，请检查用户名和密码');
        }
      } catch (error) {
        this.loginError = error.message || '登录失败，请稍后重试';
        uni.showToast({
          title: this.loginError,
          icon: 'none',
          duration: 2000
        });
      } finally {
        this.isLoading = false;
      }
    }
  },
  
  onLoad() {
    // 在开发环境下跳过登录状态检查，方便开发测试
    // 使用store检查是否已登录
    // if (store.user.checkLogin()) {
    //   uni.switchTab({
    //     url: '/pages/index/index'
    //   });
    // }
  }
};
</script>

<style scoped>
.login-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 60rpx 40rpx;
  box-sizing: border-box;
  justify-content: center;
  align-items: center;
}

.login-form {
  width: 100%;
  max-width: 600rpx;
  background-color: #ffffff;
  border-radius: 24rpx;
  padding: 60rpx 40rpx;
  box-shadow: 0 10rpx 40rpx rgba(0, 0, 0, 0.1);
  box-sizing: border-box;
}

.logo-container {
  text-align: center;
  margin-bottom: 60rpx;
}

.logo-text {
  font-size: 48rpx;
  font-weight: bold;
  color: #1890ff;
  display: block;
}

.logo-subtitle {
  font-size: 28rpx;
  color: #666;
  margin-top: 20rpx;
  display: block;
}

.form-group {
  margin-bottom: 36rpx;
}

.form-group.error .input-wrapper {
  border-color: #ff4d4f;
}

.input-wrapper {
  display: flex;
  align-items: center;
  border: 2rpx solid #d9d9d9;
  border-radius: 12rpx;
  padding: 0 20rpx;
  height: 96rpx;
  background-color: #ffffff;
  transition: all 0.3s ease;
}

.input-icon {
  font-size: 36rpx;
  margin-right: 20rpx;
}

.form-input {
  flex: 1;
  height: 100%;
  font-size: 32rpx;
}

.input-action {
  font-size: 32rpx;
  padding: 10rpx;
  cursor: pointer;
}

.error-text {
  color: #ff4d4f;
  font-size: 24rpx;
  margin-top: 10rpx;
  display: block;
}

.error-message {
  display: flex;
  align-items: center;
  padding: 24rpx;
  background-color: #fff1f0;
  border: 2rpx solid #ffccc7;
  border-radius: 12rpx;
  margin-bottom: 40rpx;
  font-size: 28rpx;
  color: #f5222d;
}

.error-icon {
  margin-right: 12rpx;
  font-size: 32rpx;
}

.login-button {
  width: 100%;
  height: 96rpx;
  line-height: 96rpx;
  background-color: #1890ff;
  color: #ffffff;
  border-radius: 12rpx;
  font-size: 36rpx;
  font-weight: bold;
  margin-top: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.3s ease;
}

.login-button:active {
  background-color: #40a9ff;
}

.login-button[disabled] {
  background-color: #d9d9d9;
  color: rgba(0, 0, 0, 0.25);
}

.loading-icon {
  margin-right: 12rpx;
  font-size: 32rpx;
}

.test-account {
  margin-top: 40rpx;
  padding: 24rpx;
  background-color: #f0f8ff;
  border-radius: 12rpx;
  border: 2rpx solid #bae7ff;
}

.test-account-title {
  font-size: 28rpx;
  color: #1890ff;
  font-weight: bold;
  display: block;
  margin-bottom: 12rpx;
}

.test-account-info {
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
}
</style>