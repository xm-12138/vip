// 全局状态管理
import user from './user';

const store = {
    user
};

// 初始化所有状态
store.init = function() {
    this.user.init();
};

export default store;