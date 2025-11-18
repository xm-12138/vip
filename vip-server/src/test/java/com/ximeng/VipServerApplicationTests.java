package com.ximeng;

import com.ximeng.service.impl.ImgORCServiceImpl;
import com.ximeng.utils.LicensePlateRecognizer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.json.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;

@SpringBootTest
class VipServerApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void LicensePlateRecognizerTest() {



        try {
            LicensePlateRecognizer recognizer = new LicensePlateRecognizer();


            // 替换为您的图片路径
            String imagePath = "D:\\Desktop\\774472b3ecd3b9001e16d538c2c8b78d.jpg";
            MultipartFile file = null;

            // 调用识别方法
            String result = recognizer.recognizeLicensePlate(imagePath, true, true, true);

            try {
                JSONObject jsonObject = new JSONObject(result);
                long logId = jsonObject.getLong("log_id");
                System.out.println("log_id: " + logId);

                JSONArray wordsResult = jsonObject.getJSONArray("words_result");
                System.out.println("共识别到 " + wordsResult.length() + " 个车牌");

                for (int i = 0; i < wordsResult.length(); i++) {
                    JSONObject plate = wordsResult.getJSONObject(i);
                    String number = plate.getString("number");
                    String color = plate.getString("color");
                    JSONArray vertexesLocation = plate.getJSONArray("vertexes_location");

                    System.out.println("号码: " + number);

                    // 打印位置信息
                    System.out.println("位置信息:");
                    for (int j = 0; j < vertexesLocation.length(); j++) {
                        JSONObject point = vertexesLocation.getJSONObject(j);
                        int x = point.getInt("x");
                        int y = point.getInt("y");
                        System.out.println("点 " + (j + 1) + ": x=" + x + ", y=" + y);
                    }

                    // 打印遮挡信息
                    if (plate.has("cover_info")) {
                        System.out.println("遮挡信息: " + plate.getString("cover_info"));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            System.out.println("==================");
            // 解析并打印结果
            recognizer.parseResult(result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Test
    void ImgORCServiceImplTest() {
        String imgPath = "D:\\Desktop\\774472b3ecd3b9001e16d538c2c8b78d.jpg";
        try {
            String result = ImgORCServiceImpl.imgORC(imgPath);
            System.out.println("识别结果:");
            System.out.println(result);
        } catch (Exception e) {
            e.printStackTrace();
        }


    }



}
