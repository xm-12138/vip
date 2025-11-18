package com.ximeng.controller;

import com.ximeng.result.Result;
import com.ximeng.service.impl.ImgORCServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api")
public class LicensePlateController {

    @Autowired
    private ImgORCServiceImpl imgORCService;  // 注入服务类（非静态调用）

    @RequestMapping("/recognize")
    public Result uploadFile(@RequestParam("file") MultipartFile file) {
        // 校验文件合法性
        if (file.isEmpty()) {
            log.error("上传文件为空");
            return Result.error("请上传有效的图片文件");
        }

        // 日志打印文件信息
        log.info("文件名: {}", file.getOriginalFilename());
        log.info("文件大小MB: {}", file.getSize() / 1024.0 / 1024.0);  // 保留小数更精准

        try {
            // 直接传递MultipartFile给OCR服务，无需临时文件
            String licensePlate = imgORCService.imgORC(file);
            if (licensePlate == null) {
                return Result.success("未识别到车牌信息");
            }
            return Result.success(licensePlate);
        } catch (Exception e) {
            log.error("车牌识别失败", e);  // 打印完整异常栈，便于排查
            return Result.error("车牌识别失败，请稍后重试");
        }
    }
}