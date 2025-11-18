package com.ximeng.utils;



import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.context.annotation.Bean;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

/**
 * 百度车牌识别API调用工具类
 */

public class LicensePlateRecognizer {
    // API访问密钥 (请替换为您自己的API Key和Secret Key)
    private static final String API_KEY = "Y8zD0u3k3VIEDwqQnKl55HkU";
    private static final String SECRET_KEY = "9e86Cvg7BeglW2TJRKzYhcSL1MqxGvLL";

    // 获取access_token的URL
    private static final String ACCESS_TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token";
    // 车牌识别API的URL
    private static final String LICENSE_PLATE_URL = "https://aip.baidubce.com/rest/2.0/ocr/v1/license_plate";

    /**
     * 获取access_token
     * @return access_token
     * @throws Exception 异常
     */
    public String getAccessToken() throws Exception {
        String url = ACCESS_TOKEN_URL + "?grant_type=client_credentials"
                + "&client_id=" + API_KEY
                + "&client_secret=" + SECRET_KEY;

        URL obj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        con.setRequestMethod("GET");

        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();

        // 解析JSON获取access_token
        JSONObject jsonObject = new JSONObject(response.toString());
        return jsonObject.getString("access_token");
    }


    public String recognizeLicensePlate(MultipartFile file, boolean multiDetect,
                                        boolean detectComplete, boolean detectRisk) throws Exception {
        // 获取access_token
        String accessToken = getAccessToken();

        // 从MultipartFile读取字节流并进行base64编码
        byte[] imageData = file.getBytes();  // 直接获取字节数组
        String base64Image = Base64.getEncoder().encodeToString(imageData);
        String encodedImage = URLEncoder.encode(base64Image, "UTF-8");

        // 构建请求参数
        StringBuilder params = new StringBuilder();
        params.append("image=").append(encodedImage);
        params.append("&multi_detect=").append(multiDetect);
        params.append("&detect_complete=").append(detectComplete);
        params.append("&detect_risk=").append(detectRisk);

        // 构建完整请求URL
        String url = LICENSE_PLATE_URL + "?access_token=" + accessToken;

        // 发送POST请求
        URL obj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        con.setDoOutput(true);

        try (DataOutputStream wr = new DataOutputStream(con.getOutputStream())) {
            wr.writeBytes(params.toString());
            wr.flush();
        }

        // 读取响应
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();

        return response.toString();
    }



    /**
     * 识别图片中的车牌
     * 识别文件路径
     * @param imagePath 图片路径
     * @param multiDetect 是否检测多张车牌
     * @param detectComplete 是否开启遮挡检测
     * @param detectRisk 是否开启PS检测
     * @return 识别结果JSON字符串
     * @throws Exception 异常
     */
    public String recognizeLicensePlate(String imagePath, boolean multiDetect,
                                        boolean detectComplete, boolean detectRisk) throws Exception {
        // 获取access_token
        String accessToken = getAccessToken();

        // 读取图片并进行base64编码
        byte[] imageData = Files.readAllBytes(Paths.get(imagePath));
        String base64Image = Base64.getEncoder().encodeToString(imageData);
        String encodedImage = URLEncoder.encode(base64Image, "UTF-8");

        // 构建请求参数
        StringBuilder params = new StringBuilder();
        params.append("image=").append(encodedImage);
        params.append("&multi_detect=").append(multiDetect);
        params.append("&detect_complete=").append(detectComplete);
        params.append("&detect_risk=").append(detectRisk);

        // 构建完整请求URL
        String url = LICENSE_PLATE_URL + "?access_token=" + accessToken;

        // 发送POST请求
        URL obj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        con.setDoOutput(true);

        try (DataOutputStream wr = new DataOutputStream(con.getOutputStream())) {
            wr.writeBytes(params.toString());
            wr.flush();
        }

        // 读取响应
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();

        return response.toString();
    }

    /**
     * 识别图片中的车牌（使用默认参数）
     * @param imagePath 图片路径
     * @return 识别结果JSON字符串
     * @throws Exception 异常
     */
    public String recognizeLicensePlate(String imagePath) throws Exception {
        return recognizeLicensePlate(imagePath, false, false, false);
    }

    /**
     * 解析识别结果
     *
     * @param jsonResult 识别结果JSON字符串
     * @return
     */
    public String parseResult(String jsonResult) {
        JSONObject jsonObject = new JSONObject(jsonResult);
        System.out.println("log_id: " + jsonObject.getLong("log_id"));

        JSONArray results = jsonObject.getJSONArray("words_result");
        System.out.println("共识别到 " + results.length() + " 个车牌");

        for (int i = 0; i < results.length(); i++) {
            JSONObject plate = results.getJSONObject(i);
            System.out.println("\n第 " + (i + 1) + " 个车牌:");
            System.out.println("颜色: " + plate.getString("color"));
            System.out.println("号码: " + plate.getString("number"));

            // 打印置信度
            JSONArray probabilities = plate.getJSONArray("probability");
            System.out.print("置信度: ");
            for (int j = 0; j < probabilities.length(); j++) {
                System.out.print(probabilities.getDouble(j) + " ");
            }
            System.out.println();

            // 打印位置信息
            JSONArray vertexes = plate.getJSONArray("vertexes_location");
            System.out.println("位置信息:");
            for (int j = 0; j < vertexes.length(); j++) {
                JSONObject point = vertexes.getJSONObject(j);
                System.out.println("点 " + (j + 1) + ": x=" + point.getInt("x") + ", y=" + point.getInt("y"));
            }

            // 打印遮挡信息（如果有）
            if (plate.has("cover_info")) {
                System.out.println("遮挡信息: " + plate.getString("cover_info"));
            }

            // 打印PS检测信息（如果有）
            if (plate.has("edit_tool") && !plate.getString("edit_tool").isEmpty()) {
                System.out.println("PS检测: " + plate.getString("edit_tool"));
            }
        }
        return jsonResult;
    }

//    /**
//     * 主方法用于测试
//     * @param args 命令行参数
//     */
//    public static void main(String[] args) {
//        try {
//            LicensePlateRecognizer recognizer = new LicensePlateRecognizer();
//            // 替换为您的图片路径
//            String imagePath = "test.jpg";
//
//            // 调用识别方法
//            String result = recognizer.recognizeLicensePlate(imagePath, true, true, true);
//
//            // 解析并打印结果
//            recognizer.parseResult(result);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
}