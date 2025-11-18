//package com.ximeng.dome;
//
//import org.opencv.core.*;
//
//import org.opencv.photo.Photo;
//import org.opencv.imgcodecs.Imgcodecs;
//import org.opencv.imgproc.CLAHE;
//import org.opencv.imgproc.Imgproc;
//import org.springframework.stereotype.Service;
//
//import java.io.IOException;
//import java.nio.file.Files;
//
//@Service
//public class SpecialLicensePlateService {
//    static{ System.loadLibrary(Core.NATIVE_LIBRARY_NAME); }
//    public String preprocess(String imagePath) throws IOException {
//        // 加载图像
//        Mat src = Imgcodecs.imread(imagePath, Imgcodecs.IMREAD_GRAYSCALE);
//        Mat dst = new Mat();
//        // 去噪
//        Photo.fastNlMeansDenoising(src, dst, 10, 7, 21);
//        // 二值化
//        Imgproc.threshold(dst, dst, 0, 255, Imgproc.THRESH_BINARY + Imgproc.THRESH_OTSU);
//        // 增强对比度 - 创建CLAHE对象
//        CLAHE clahe = Imgproc.createCLAHE();
//        clahe.setClipLimit(4.0);
//        clahe.apply(dst, dst);
//        // 保存处理后的图像到指定路径
//        String processedImagePath = Files.createTempFile("processed_", ".jpg").toAbsolutePath().toString();
//
//        Imgcodecs.imwrite(processedImagePath, dst);
//        return processedImagePath;
//    }
//}