/**
 * 车牌识别相关接口
 */

// 从环境变量中统一获取API基础地址，与member.js保持一致
export let BASE_URL = process.env.VUE_APP_API_BASE_URL || '';
console.log(process.env.VUE_APP_API_BASE_URL);


/**
 * 压缩图片并转换为JPG格式
 * @param {String} tempFilePath - 原始图片临时路径
 * @param {Object} options - 压缩选项
 * @param {Number} options.maxWidth - 最大宽度
 * @param {Number} options.maxHeight - 最大高度
 * @param {Number} options.quality - 压缩质量 (0-1)
 * @returns {Promise<String>} - 压缩后的图片路径
 */
export function compressAndConvertImage(tempFilePath, options = {}) {
  return new Promise((resolve, reject) => {
    const {
      maxWidth = 1080,
      maxHeight = 1080,
      quality = 0.8
    } = options;

    // 获取图片信息
    uni.getImageInfo({
      src: tempFilePath,
      success: (imageInfo) => {
        console.log('原图信息:', {
          width: imageInfo.width,
          height: imageInfo.height,
          size: imageInfo.size || '未知',
          type: imageInfo.type || '未知'
        });

        // 计算压缩后的尺寸，保持宽高比
        let width = imageInfo.width;
        let height = imageInfo.height;

        if (width > height) {
          if (width > maxWidth) {
            height = Math.round((height * maxWidth) / width);
            width = maxWidth;
          }
        } else {
          if (height > maxHeight) {
            width = Math.round((width * maxHeight) / height);
            height = maxHeight;
          }
        }

        console.log('压缩后尺寸:', { width, height });

        // 创建canvas上下文
        const ctx = uni.createCanvasContext('compressCanvas');
        
        // 绘制图片到canvas，实现压缩和格式转换
        ctx.drawImage(tempFilePath, 0, 0, width, height);
        ctx.draw(false, () => {
          // 将canvas内容导出为图片，指定格式为jpg
          uni.canvasToTempFilePath({
            canvasId: 'compressCanvas',
            width: width,
            height: height,
            destWidth: width,
            destHeight: height,
            fileType: 'jpg', // 强制转换为jpg格式
            quality: quality, // 压缩质量
            success: (res) => {
              console.log('图片压缩转换成功，临时路径:', res.tempFilePath);
              resolve(res.tempFilePath);
            },
            fail: (err) => {
              console.error('图片压缩转换失败:', err);
              reject(new Error(`图片处理失败: ${err.errMsg}`));
            }
          });
        });
      },
      fail: (err) => {
        console.error('获取图片信息失败:', err);
        reject(new Error(`无法获取图片信息: ${err.errMsg}`));
      }
    });
  });
}

// 命名导出
export function recognizePlate(tempFilePath) {
  return new Promise((resolve, reject) => {
    if (!tempFilePath) {
      reject(new Error('请选择图片'))
      return
    }

    // 构建完整的API地址，根据后端接口修改为/recognize
    const fullUrl = '/api/recognize';
    const url = fullUrl.startsWith('http') ? fullUrl : `${BASE_URL}${fullUrl}`;
    console.log('OCR Request URL:', url);

    uni.uploadFile({
      url: url, // 使用完整的后端API地址
      filePath: tempFilePath,
      name: 'file', // 后端接收文件的字段名
      header: {
        // 'Content-Type': 'multipart/form-data'
      },
      success: (res) => {
        try {
          // 后端返回JSON格式 {"code":1,"msg":null,"data":"豫AGZ3088"}
          let result = res.data
          console.log('OCR Raw Result:', result)
          
          // 确保解析为JSON对象
          if (typeof result === 'string') {
            result = JSON.parse(result)
          }
          
          // 处理识别结果
          if (result.code === 1 && result.data) {
            // 成功识别，返回data字段中的车牌
            console.log('OCR Recognized Plate:', result.data)
            resolve(result.data)
          } else {
            // 识别失败
            const errorMsg = result.msg || '车牌识别失败，请重新拍摄'
            reject(new Error(errorMsg))
          }
        } catch (e) {
          console.error('OCR Parse Error:', e)
          reject(new Error('识别结果解析失败'))
        }
      },
      fail: (err) => {
        reject(new Error(`上传失败: ${err.errMsg}`))
      },
      complete: () => {
        // 可添加加载状态关闭逻辑
      }
    })
  })
}

// 默认导出，保持向后兼容
export default {
  /**
   * 上传图片识别车牌
   * @param {String} tempFilePath - 本地图片临时路径
   * @returns {Promise} - 识别结果
   */
  // 使用命名导出的函数，保持默认导出对象的功能
  recognizePlate
}