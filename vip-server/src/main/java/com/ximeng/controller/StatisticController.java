// com.ximeng.controller.StatisticController.java
package com.ximeng.controller;

//import com.github.pagehelper.PageInfo;
import com.github.pagehelper.PageInfo;

import com.ximeng.result.Result;
import com.ximeng.service.SwipeRecordService;
import com.ximeng.service.StatisticService;
import com.ximeng.vo.StatisticVO;
import com.ximeng.vo.SwipeRecordVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@Slf4j
@RestController
@RequestMapping("/api/statistic")
public class StatisticController {

    @Autowired
    private StatisticService statisticService;

    @Autowired
    private SwipeRecordService swipeRecordService;

    @GetMapping("/home")
    public Result<StatisticVO> getHomePageStatistics() {
        log.info("获取首页统计数据");
        StatisticVO vo = statisticService.getHomePageStatistics();
        return Result.success(vo);
    }

    @GetMapping("/swipe-records")
    public Result<PageInfo<SwipeRecordVO>> getSwipeRecords(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {

        log.info("获取划卡记录，pageNum={}, pageSize={}, keyword={}", pageNum, pageSize, keyword);

        PageInfo<SwipeRecordVO> page = swipeRecordService.getSwipeRecords(pageNum, pageSize, keyword);
        return Result.success(page);
    }
}