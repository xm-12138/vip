//package com.ximeng.controller;
//
//
//import com.github.pagehelper.PageInfo;
//import com.ximeng.service.SwipeRecordService;
//import com.ximeng.vo.SwipeRecordVO;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import java.util.Map;
//
//@RestController
//public class SwipeRecordController {
//
//    @Autowired
//    private SwipeRecordService swipeRecordService;
//
//
//    @GetMapping("/api/statistic/swipe-records")
//    public PageInfo<SwipeRecordVO> getSwipeRecords(
//            @RequestParam Integer page,
//            @RequestParam Integer pageSize) {
//        return swipeRecordService.getSwipeRecords(page, pageSize);
//    }
//}