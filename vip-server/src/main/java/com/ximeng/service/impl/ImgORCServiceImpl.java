package com.ximeng.service.impl;

import com.ximeng.utils.LicensePlateRecognizer;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class ImgORCServiceImpl {

    public String imgORC(MultipartFile file) throws Exception {
        if (file.isEmpty()) {
            log.error("上传文件为空");
            return null;
        }

        LicensePlateRecognizer recognizer = new LicensePlateRecognizer();
        // 直接调用工具类的MultipartFile重载方法
        String result = recognizer.recognizeLicensePlate(file, true, true, true);

        try {
            JSONObject jsonObject = new JSONObject(result);
            long logId = jsonObject.getLong("log_id");
            log.info("log_id: {}", logId);

            JSONArray wordsResult = jsonObject.getJSONArray("words_result");
            log.info("共识别到 {} 个车牌", wordsResult.length());

            if (wordsResult.length() > 0) {
                JSONObject plate = wordsResult.getJSONObject(0);
                String number = plate.getString("number");
                log.info("识别车牌: {}", number);
                return number;
            }
        } catch (Exception e) {
            log.error("解析车牌识别结果失败", e);
        }
        return null;
    }
}