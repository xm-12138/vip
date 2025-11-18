/**
 * 统计相关接口
 */

// 从环境变量中统一获取API基础地址，与member.js保持一致
export let BASE_URL = process.env.VUE_APP_API_BASE_URL || '';
console.log(process.env.VUE_APP_API_BASE_URL);


/**
 * 通用请求处理函数
 * @param {string} url - 请求URL
 * @param {object} options - 请求选项
 * @returns {Promise} 请求结果
 */
async function request(url, options = {}) {
    try {
        const res = await uni.request({
            url: `${BASE_URL}${url}`,
            ...options,
            header: {
                'Content-Type': 'application/json',
                ...options.header
            }
        });
        
        // 处理响应
        if (res.statusCode === 200) {
            // 检查响应数据是否包含必要的字段
            if (!res.data) {
                throw new Error('响应数据为空');
            }
            // 检查是否为预期的API响应格式
            if (res.data.code === undefined) {
                // 如果不是预期的格式，返回原始数据
                console.warn('响应数据格式不符合预期，缺少code字段:', res.data);
                return { code: 0, data: res.data, message: '数据获取成功' };
            }
            return res.data;
        } else {
            console.error('请求失败，状态码:', res.statusCode);
            throw new Error(`请求失败: ${res.statusCode}`);
        }
    } catch (error) {
        console.error('请求异常:', error);
        // 抛出带有更详细信息的错误
        throw new Error(`网络请求失败: ${error.message || '未知错误'}`);
    }
}

/**
 * 获取统计数据
 * @returns {Promise} 统计数据
 */
export async function getStatistics() {
    try {
        const res = await request('/api/statistic/home', {
            method: 'GET'
        });
        return res;
    } catch (error) {
        console.error('获取统计数据异常:', error);
        // 可以在这里添加重试逻辑或者返回默认数据
        throw error;
    }
}

/**
 * 获取指定日期的统计数据
 * @param {string} date - 日期，格式：YYYY-MM-DD
 * @returns {Promise} 统计数据
 */
export async function getStatisticsByDate(date) {
    if (!date || typeof date !== 'string') {
        throw new Error('日期参数无效');
    }
    try {
        const res = await request('/api/statistic/date', {
            method: 'GET',
            data: {
                date: date
            }
        });
        return res;
    } catch (error) {
        console.error('获取指定日期统计数据异常:', error);
        throw error;
    }
}

/**
 * 获取日期范围内的统计数据
 * @param {string} startDate - 开始日期，格式：YYYY-MM-DD
 * @param {string} endDate - 结束日期，格式：YYYY-MM-DD
 * @returns {Promise} 统计数据
 */
export async function getStatisticsByRange(startDate, endDate) {
    if (!startDate || !endDate || typeof startDate !== 'string' || typeof endDate !== 'string') {
        throw new Error('日期范围参数无效');
    }
    try {
        const res = await request('/api/statistic/range', {
            method: 'GET',
            data: {
                startDate: startDate,
                endDate: endDate
            }
        });
        return res;
    } catch (error) {
        console.error('获取日期范围统计数据异常:', error);
        throw error;
    }
}

/**
 * 获取划卡记录列表
 * @param {Object} params - 查询参数
 * @param {number} params.page - 页码，默认为1
 * @param {number} params.pageSize - 每页数量，默认为20
 * @param {string} params.keyword - 搜索关键词（会员姓名或卡号）
 * @param {string} params.cardType - 卡类型筛选
 * @param {string} params.startDate - 开始日期
 * @param {string} params.endDate - 结束日期
 * @returns {Promise} 划卡记录列表
 */
export async function getSwipeRecords(params = {}) {
    // 参数验证
    const page = params.page || 1;
    const pageSize = params.pageSize || 20;
    
    if (typeof page !== 'number' || typeof pageSize !== 'number' || page < 1 || pageSize < 1) {
        throw new Error('分页参数无效');
    }
    
    try {
        const requestParams = {
            page,
            pageSize
        };
        
        // 添加可选参数
        if (params.keyword && typeof params.keyword === 'string') {
            requestParams.keyword = params.keyword;
        }
        
        if (params.cardType && typeof params.cardType === 'string') {
            requestParams.cardType = params.cardType;
        }
        
        if (params.startDate && typeof params.startDate === 'string') {
            requestParams.startDate = params.startDate;
        }
        
        if (params.endDate && typeof params.endDate === 'string') {
            requestParams.endDate = params.endDate;
        }
        
        const res = await request('/api/statistic/swipe-records', {
            method: 'GET',
            data: requestParams
        });
        return res;
    } catch (error) {
        console.error('获取划卡记录异常:', error);
        throw error;
    }
}

// 导出默认对象，方便导入使用
export default {
    getStatistics,
    getStatisticsByDate,
    getStatisticsByRange,
    getSwipeRecords
};