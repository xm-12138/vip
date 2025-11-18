//package com.ximeng.dome;
//
//
//import org.bytedeco.javacpp.*;
//import org.bytedeco.leptonica.*;
//import org.bytedeco.tesseract.*;
//import org.springframework.stereotype.Service;
//
//import java.io.File;
//
//import static org.bytedeco.leptonica.global.leptonica.pixDestroy;
//import static org.bytedeco.leptonica.global.leptonica.pixRead;
//
//@Service
//public class LicensePlateRecognitionService {
//    public String recognizeLicensePlate(String imagePath) {
//        // 创建TessBaseAPI对象
//        TessBaseAPI api = new TessBaseAPI();
//        // 初始化Tesseract
//        // 这行代码需要指向你的Tesseract安装路径的`tessdata`目录
//        if (api.Init("D:\\Tesseract-OCR\\tessdata", "eng") != 0) {
//            System.err.println("Could not initialize tesseract.");
//            System.exit(1);
//        }
//        // 打开图片文件
//        PIX image = pixRead(imagePath);
//        if (image == null) {
//            System.err.println("Could not open input image.");
//            System.exit(1);
//        }
//        // 设置要识别的图像
//        api.SetImage(image);
//        // 获取识别结果并释放资源
//        String result = api.GetUTF8Text().getString();
//        api.End();
//        pixDestroy(image);
//        return result;
//    }
//}