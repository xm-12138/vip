// 封装会员相关的 API 请求
// 从环境变量中统一获取API基础地址，方便管理

// 由于后端已解决跨域问题，我们直接使用完整的后端URL地址
export let BASE_URL = process.env.VUE_APP_API_BASE_URL || '';
console.log(process.env.VUE_APP_API_BASE_URL);


function request(options) {
    return new Promise((resolve, reject) => {
        // 直接拼接完整URL地址，因为后端已解决跨域问题
        const url = options.url.startsWith('http') ? options.url : `${BASE_URL}${options.url}`;
        // 调试信息：方便在控制台确认最终请求的 URL、方法和参数
        console.log('Request URL:', url, 'method:', options.method || 'GET', 'data:', options.data || {});
        
        // 为请求设置 header，并根据 Content-Type 对数据进行序列化
        const headers = { ...(options.header || {}) };
        if (!headers['Content-Type'] && options.method === 'POST') {
            headers['Content-Type'] = 'application/json';
        }

        // 序列化数据：如果是 form-urlencoded，则将对象序列化为 key=val&... 的字符串
        // 对于application/json，直接使用对象格式，uni.request会自动序列化为JSON
        let requestData = options.data || {};
        const contentType = headers['Content-Type'] || headers['content-type'] || '';
        if (contentType.indexOf('application/x-www-form-urlencoded') !== -1 && requestData && typeof requestData === 'object') {
            requestData = Object.keys(requestData).map(key => {
                const val = requestData[key] === undefined || requestData[key] === null ? '' : requestData[key];
                return encodeURIComponent(key) + '=' + encodeURIComponent(String(val));
            }).join('&');
        }
        
        uni.request({
            url, 
            method: options.method || 'GET',
            data: requestData,
            header: headers,
            success: (res) => {
                // uni.request 在不同平台返回结构可能不同，这里做下兼容
                console.log('Response:', res);
                
                // 检查HTTP状态码
                if (res && res.statusCode && res.statusCode >= 400) {
                    // 添加更多错误信息
                    const errorMsg = res.data && res.data.message ? 
                        `HTTP ${res.statusCode}: ${res.data.message}` : 
                        `HTTP ${res.statusCode}`;
                    return reject(new Error(errorMsg));
                }
                
                // 获取响应数据
                const data = res && res.data ? res.data : res;
                
                // 根据用户提供的后端格式，code=1表示成功
                if (data && data.code !== undefined) {
                    console.log('Response code:', data.code);
                    if (data.code === 1) {
                        // 成功时返回完整数据，让调用方决定如何处理
                        resolve(data);
                    } else {
                        // 其他code值视为错误
                        reject(new Error(data.msg || `Request failed with code: ${data.code}`));
                    }
                } else {
                    // 如果没有code字段，直接返回数据
                    resolve(data);
                }
            },
            fail: (err) => {
                console.error('Request failed:', err);
                reject(err);
            }
        });
    });
}

export function getMembers(params = {}) {
    // 使用后端提供的接口路径
    return request({ url: '/vip/vipList', method: 'GET', data: params });
}

// 划卡接口 - 向后端发送划卡请求
export function swipeCard(id, params = {}) {
    // 假设后端划卡接口路径为/vip/swipeCard，使用POST方法
    return request({ 
        url: `/vip/swipeCard?id=${id}`, 
        method: 'POST', 
        data: { 
            ...params, 
            imageUrl: params.imageUrl || null, // 新增图片URL参数
            timestamp: new Date().getTime() 
        }
     });
 }

// 开卡接口 - 向后端发送会员开卡请求
export function createMember(params = {}) {
    // 使用application/json格式发送请求，符合后端接口规范
    return request({
        url: '/vip/addVip',
        method: 'POST',
        // 确保使用正确的Content-Type
        header: { 'Content-Type': 'application/json' },
        // 按照后端要求的JSON格式传递参数
        data: {
            userName: params.userName || '',
            phone: params.phone || '',
            car: params.car || '',
            cardType: params.cardType || 1,
            money: params.money || 0,
            ciShu: params.ciShu || 0,
            discount: params.discount || 10,
            validityDate: params.validityDate || null,
            remark: params.remark || '备注',
            timestamp: new Date().getTime()
        }
    });
}

// 充值接口 - 向后端发送会员充值请求
export function recharge(id, params = {}) {
    // 使用application/json格式发送请求
    return request({
        url: '/vip/recharge',
        method: 'POST',
        header: { 'Content-Type': 'application/json' },
        data: {
            id: id || '',
            amount: params.amount || 0,
            times: params.times || 0,
            validity: params.validity || null,
            remark: params.remark || '',
            timestamp: new Date().getTime()
        }
    });
}

// 登录接口
export function login(params = {}) {
    return request({
        url: '/api/login',
        method: 'POST',
        data: params
    });
}

export default {
    getMembers,
    swipeCard,
    createMember,
    recharge,
    login
};
