package com.ximeng.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.math.BigDecimal;


@Mapper
public interface StatisticMapper {

    // 查询今日营业额（充值记录中今日的充值金额总和）
    @Select("SELECT COALESCE(SUM(recharge_amount), 0) FROM recharge_records WHERE DATE(recharge_time) = CURDATE()")
    BigDecimal getTodayTurnover();

    // 查询昨日营业额
    @Select("SELECT COALESCE(SUM(recharge_amount), 0) FROM recharge_records WHERE DATE(recharge_time) = DATE_SUB(CURDATE(), INTERVAL 1 DAY)")
    BigDecimal getYesterdayTurnover();

    // 查询今日新开卡数量（会员卡今日创建的数量）
    @Select("SELECT COUNT(*) FROM membership_card WHERE DATE(create_time) = CURDATE()")
    Integer getTodayNewCards();

    // 查询昨日新开卡数量
    @Select("SELECT COUNT(*) FROM membership_card WHERE DATE(create_time) = DATE_SUB(CURDATE(), INTERVAL 1 DAY)")
    Integer getYesterdayNewCards();

    // 查询今日划卡次数
    @Select("SELECT COUNT(*) FROM card_swiping_records WHERE DATE(swiping_time) = CURDATE()")
    Integer getTodaySwipingTimes();

    // 查询昨日划卡次数
    @Select("SELECT COUNT(*) FROM card_swiping_records WHERE DATE(swiping_time) = DATE_SUB(CURDATE(), INTERVAL 1 DAY)")
    Integer getYesterdaySwipingTimes();


    // 查询客户总数量
    @Select("SELECT COUNT(*) FROM member")
    Integer getCustomerCount();

//    查询计次卡总数量
    @Select("SELECT COUNT(*) FROM membership_card WHERE card_type = '1'")
    Integer getCountCardCount();

    // 查询计次卡剩余总次数
    @Select("SELECT SUM(remaining_times) FROM membership_card WHERE card_type = '1'")
    Integer getCountCardRemainingCount();

    // 查询年卡总数量
    @Select("SELECT COUNT(*) FROM membership_card WHERE card_type = '2'")
    Integer getYearCardCount();

    // 查询年卡剩余总天数
    @Select("SELECT SUM(valid_end) FROM membership_card WHERE card_type = '2'")
    Integer getYearCardRemainingCount();

    // 查询储值卡总数量
    @Select("SELECT COUNT(*) FROM membership_card WHERE card_type = '3'")
    Integer getValueCardCount();

    // 获取储值卡剩余总金额
    @Select("SELECT SUM(amount) FROM membership_card WHERE card_type = '3'")
    BigDecimal getValueCardRemainingCount();

    // 获取套餐卡总数量
    @Select("SELECT COUNT(*) FROM membership_card WHERE card_type = '4'")
    Integer getComboCardCount();

    // 获取套餐卡剩余总次数
    @Select("SELECT SUM(total_times) FROM membership_card WHERE card_type = '4'")
    Integer getComboCardRemainingCount();
}