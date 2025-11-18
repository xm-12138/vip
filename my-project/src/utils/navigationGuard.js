// 导航守卫，用于路由拦截
import store from '@/store/index';

// 是否为开发模式，允许跳过登录验证
const isDevMode = process.env.NODE_ENV === 'development' || true; // 强制设置为true以便开发测试

// 不需要登录的页面列表
const whiteList = ['/pages/login/index'];

// 路由拦截函数
export function setupNavigationGuard() {
    // 监听路由切换
    uni.addInterceptor('navigateTo', {
        invoke(to) {
            // 在开发模式下或已登录或在白名单中，允许访问
            if (isDevMode || !needLogin(to.url) || store.user.checkLogin()) {
                return true;
            } else {
                // 需要登录但未登录，重定向到登录页
                redirectToLogin(to.url);
                return false;
            }
        }
    });
    
    // 拦截switchTab
    uni.addInterceptor('switchTab', {
        invoke(to) {
            // 在开发模式下或已登录或在白名单中，允许访问
            if (isDevMode || !needLogin(to.url) || store.user.checkLogin()) {
                return true;
            } else {
                // 需要登录但未登录，重定向到登录页
                redirectToLogin(to.url);
                return false;
            }
        }
    });
    
    // 拦截reLaunch
    uni.addInterceptor('reLaunch', {
        invoke(to) {
            // 在开发模式下或已登录或在白名单中，允许访问
            if (isDevMode || !needLogin(to.url) || store.user.checkLogin()) {
                return true;
            } else {
                // 需要登录但未登录，重定向到登录页
                redirectToLogin(to.url);
                return false;
            }
        }
    });
}

// 判断页面是否需要登录
function needLogin(url) {
    // 从url中提取页面路径（去掉参数部分）
    const path = url.split('?')[0];
    // 如果不在白名单中，则需要登录
    return !whiteList.includes(path);
}

// 重定向到登录页
function redirectToLogin(redirectUrl) {
    // 保存当前页面，以便登录后返回
    uni.setStorageSync('redirect_after_login', redirectUrl);
    
    // 跳转到登录页
    uni.redirectTo({
        url: '/pages/login/index'
    });
    
    // 提示用户需要登录
    uni.showToast({
        title: '请先登录',
        icon: 'none'
    });
}

export default {
    setupNavigationGuard,
    needLogin,
    redirectToLogin
};