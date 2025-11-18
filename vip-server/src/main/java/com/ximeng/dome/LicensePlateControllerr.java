//package com.ximeng.dome;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.io.IOException;
//
//@RestController
//public class LicensePlateControllerr {

// //访问路径：http://localhost:8080/recognize1?image=D:/Desktop/git/file/3ac72b96f7918aa44ce027a25ded895b.jpg

//
//@Autowired
//    private SpecialLicensePlateService specialLicensePlateService;
//    @Autowired
//    private LicensePlateRecognitionService licensePlateRecognitionService;
//    @RequestMapping("/recognize1")
//    public String recognize(@RequestParam("image") String imagePath) throws IOException {
//        String processedImagePath = specialLicensePlateService.preprocess(imagePath);
//        String licensePlate = licensePlateRecognitionService.recognizeLicensePlate(processedImagePath);
//        return licensePlate;
//    }
//}