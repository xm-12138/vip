package com.ximeng.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {

    String uploadFile(MultipartFile filePath)throws Exception;

    
}
