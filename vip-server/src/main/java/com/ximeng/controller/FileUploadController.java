package com.ximeng.controller;


import com.ximeng.result.Result;
import com.ximeng.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api")
public class FileUploadController {

    @Autowired
    @Qualifier("localFileUploadServiceImpl")
    private FileUploadService fileUploadService;  // 自动注入 LocalFileUploadServiceImpl

    @RequestMapping("/uploadFile")
    public Result uploadFile(@RequestParam("file") MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            return Result.error("上传的文件不能为空");
        }
        try {
            String result = fileUploadService.uploadFile(file);
            log.info("文件上传成功，路径：{}", result);
//            添加识别结果到数据库



            return Result.success(result);
        } catch (Exception e) {
            log.error("上传失败", e);
            return Result.error(e.getMessage());
        }
    }

}
