package com.ximeng.service.impl;

import com.ximeng.service.FileUploadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

@Slf4j
@Service
public class LocalFileUploadServiceImpl implements FileUploadService {

    @Value("${file.path}")
    private String savePath;

    /**
     * 上传文件到本地
     *
     * @param file 上传的文件
     * @return 文件保存路径
     * @throws Exception 文件上传失败时抛出异常
     */
    @Override
    public String uploadFile(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传的文件不能为空");
        }

        log.info("上传文件: {}", file.getOriginalFilename());

        // 生成唯一文件名（防止覆盖）
        String fileName = genFileName(file.getOriginalFilename());
        String filePath = savePath + "\\" + fileName;

        // 创建目录（如果不存在）
        File dir = new File(savePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 保存文件
        file.transferTo(new File(filePath));
        log.info("文件保存成功: {}", filePath);

        return fileName;
    }

    /**
     * 生成唯一文件名，保留原始后缀
     *
     * @param originalName 原始文件名
     * @return 新的唯一文件名（UUID + 后缀）
     */
    private String genFileName(String originalName) {
        if (originalName == null || originalName.isEmpty()) {
            return UUID.randomUUID().toString();
        }
        if (originalName.contains(".")) {
            return UUID.randomUUID().toString() + originalName.substring(originalName.lastIndexOf("."));
        } else {
            return UUID.randomUUID().toString();
        }
    }


}
