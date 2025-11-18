// 用户状态管理
const USER_KEY = 'user_info';
const TOKEN_KEY = 'user_token';

export default {
    state: {
        userInfo: null,
        token: null,
        isLoggedIn: false
    },
    
    // 初始化用户状态
    init() {
        const userInfo = uni.getStorageSync(USER_KEY);
        const token = uni.getStorageSync(TOKEN_KEY);
        
        if (userInfo && token) {
            this.state.userInfo = JSON.parse(userInfo);
            this.state.token = token;
            this.state.isLoggedIn = true;
        }
    },
    
    // 设置用户信息和token
    setUserInfo(userInfo, token) {
        this.state.userInfo = userInfo;
        this.state.token = token;
        this.state.isLoggedIn = true;
        
        // 存储到本地
        uni.setStorageSync(USER_KEY, JSON.stringify(userInfo));
        uni.setStorageSync(TOKEN_KEY, token);
    },
    
    // 清除用户信息
    clearUserInfo() {
        this.state.userInfo = null;
        this.state.token = null;
        this.state.isLoggedIn = false;
        
        // 清除本地存储
        uni.removeStorageSync(USER_KEY);
        uni.removeStorageSync(TOKEN_KEY);
    },
    
    // 退出登录
    logout() {
        this.clearUserInfo();
        console.log('用户已退出登录');
    },
    
    // 获取用户信息
    getUserInfo() {
        return this.state.userInfo;
    },
    
    // 获取token
    getToken() {
        return this.state.token;
    },
    
    // 检查是否已登录
    checkLogin() {
        return this.state.isLoggedIn;
    }
};