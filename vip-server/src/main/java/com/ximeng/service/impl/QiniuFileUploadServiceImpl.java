package com.ximeng.service.impl;

import com.qiniu.http.Response;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import com.ximeng.config.QiniuConfig;
import com.ximeng.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
public class QiniuFileUploadServiceImpl implements FileUploadService {
    @Autowired
    private UploadManager uploadManager;
    @Autowired
    private QiniuConfig qiniuConfig;

    /**
     * 上传文件到七牛云存储
     *
     * @param file 待上传的文件对象
     * @return 上传成功后的响应结果（如文件 key 或错误信息）
     * @throws IOException 如果文件读取失败则抛出异常
     */
    @Override
    public String uploadFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传的文件不能为空");
        }
        Response res = uploadManager.put(file.getInputStream(), genFileName(file.getOriginalFilename()), getToken(), null, null);
        return res.bodyString();
    }


    /**
     * 生成唯一文件名，保留原始后缀
     *
     * @param fileName 原始文件名
     * @return 新的唯一文件名（UUID + 后缀）
     */
    private String genFileName(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return UUID.randomUUID().toString();
        }
        if (fileName.contains(".")) {
            return UUID.randomUUID().toString() + fileName.substring(fileName.lastIndexOf("."));
        } else {
            return UUID.randomUUID().toString();
        }
    }


    /**
     * 获取七牛云上传凭证（Token）
     *
     * @return 上传用的 Token 字符串
     */
    private String getToken() {
        Auth auth = Auth.create(qiniuConfig.getAccessKey(), qiniuConfig.getSecretKey());
        return auth.uploadToken(qiniuConfig.getBucketName());
    }
}
