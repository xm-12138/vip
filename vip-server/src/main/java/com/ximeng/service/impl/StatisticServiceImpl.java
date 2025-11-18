package com.ximeng.service.impl;

import com.ximeng.vo.StatisticVO;
import com.ximeng.mapper.StatisticMapper;
import com.ximeng.service.StatisticService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StatisticServiceImpl implements StatisticService {

    // 使用 @Autowired 注入 Mapper
    @Autowired
    private StatisticMapper statisticMapper;

    @Override
    public StatisticVO getHomePageStatistics() {
        StatisticVO vo = new StatisticVO();
        vo.setTodayTurnover(statisticMapper.getTodayTurnover());
        vo.setYesterdayTurnover(statisticMapper.getYesterdayTurnover());
        vo.setTodayNewCards(statisticMapper.getTodayNewCards());
        vo.setYesterdayNewCards(statisticMapper.getYesterdayNewCards());
        vo.setTodaySwipingTimes(statisticMapper.getTodaySwipingTimes());
        vo.setYesterdaySwipingTimes(statisticMapper.getYesterdaySwipingTimes());
        vo.setCustomerCount(statisticMapper.getCustomerCount());
        vo.setCountCardCount(statisticMapper.getCountCardCount());
        vo.setCountCardRemainingCount(statisticMapper.getCountCardRemainingCount());
        vo.setYearCardCount(statisticMapper.getYearCardCount());
        vo.setYearCardRemainingDays(statisticMapper.getYearCardRemainingCount());
        vo.setValueCardCount(statisticMapper.getValueCardCount());
        vo.setValueCardRemainingAmount(statisticMapper.getValueCardRemainingCount());
        vo.setComboCardCount(statisticMapper.getComboCardCount());
        vo.setComboCardRemainingCount(statisticMapper.getComboCardRemainingCount());
        return vo;
    }
}