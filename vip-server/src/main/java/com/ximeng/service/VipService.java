package com.ximeng.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

public interface VipService {

    List<Map> getVipList();



    // 分页查询
    List<Map> getVipListByPage(int pageNum, int pageSize);
    Integer getVipListCount();
    List<Map> searchVipList(String keyword);



    /**
     * 添加会员
     * @param vipInfo 会员信息
     */
    void addVipList(Map<String, Object> vipInfo);

    void deleteVipList();

    void updateVipList();


    /**
     * 减少会员使用次数
     * @param id 会员ID
     */
    void decreaseVipCount(Long id);


    /**
     * 根据会员ID获取会员卡ID
     * @param memberId 会员ID
     * @return 会员卡ID
     */
    Long getCardIdByMemberId(Long memberId);

    /**
     * 添加划卡记录
     * @param swipeInfo 划卡信息
     */
    void addSwipeRecord(Map<String, Object> swipeInfo);

    /**
     * 减少会员使用次数(通过会员ID)
     * @param memberId 会员ID
     * @return 影响行数
     */
    int decreaseVipCountByMemberId(Long memberId);



    /**
     * 会员充值
     * @param rechargeInfo 充值信息
     */
    void rechargeVip(Map<String, Object> rechargeInfo);
}
