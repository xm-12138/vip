package com.ximeng.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class StatisticVO {
    // 今日营业额
    private BigDecimal todayTurnover;
    // 昨日营业额
    private BigDecimal yesterdayTurnover;
    // 今日新开卡数量
    private Integer todayNewCards;
    // 昨日新开卡数量
    private Integer yesterdayNewCards;
    // 今日划卡次数
    private Integer todaySwipingTimes;
    // 昨日划卡次数
    private Integer yesterdaySwipingTimes;


    // 客户总数量
    private Integer customerCount;
    // 计次卡总数量
    private Integer countCardCount;
    // 计次卡剩余总数量
    private Integer countCardRemainingCount;
    // 年卡总数量
    private Integer yearCardCount;
    // 年卡剩余总天数
    private Integer yearCardRemainingDays;
    // 储值卡总数量
    private Integer valueCardCount;
    // 储值卡剩余总金额
    private BigDecimal valueCardRemainingAmount;
    // 套餐卡总数量
    private Integer comboCardCount;
    // 套餐卡剩余总次数
    private Integer comboCardRemainingCount;

}