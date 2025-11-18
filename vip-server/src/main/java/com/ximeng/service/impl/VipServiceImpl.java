package com.ximeng.service.impl;

import com.ximeng.mapper.VipListMapper;
import com.ximeng.service.VipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class VipServiceImpl implements VipService {


    @Autowired
    private VipListMapper VipListMapper;
//    无分页查询
    @Override
    public List<Map> getVipList() {

        List<Map> vipList = VipListMapper.getVipList();
        return vipList;
    }

    //    分页查询
    @Override
    public List<Map> getVipListByPage(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return VipListMapper.getVipListByPage(offset, pageSize);
    }

    @Override
    public Integer getVipListCount() {
        return VipListMapper.getVipListCount();
    }



    /**
     * 根据关键词搜索会员列表
     * @param keyword 关键词
     * @return 搜索结果
     */
    @Override
    public List<Map> searchVipList(String keyword) {
        return VipListMapper.searchVipList(keyword);
    }




//    @Override
//    public void addVipList(Map<String, Object> vipInfo) {
//        VipListMapper.addVipList(vipInfo);
//    }

    /**
     * 添加会员
     * @param vipInfo 会员信息
     */
    @Override
    public void addVipList(Map<String, Object> vipInfo) {

        VipListMapper.addVipList(vipInfo);
        VipListMapper.addCar(vipInfo);
        VipListMapper.addMembershipCard(vipInfo);

    }


    @Override
    public void rechargeVip(Map<String, Object> rechargeInfo) {
        // 调用Mapper进行充值操作
        VipListMapper.rechargeVip(rechargeInfo);
    }


    @Override
    public void deleteVipList() {

    }

    @Override
    public void updateVipList() {
//        VipListMapper.updateVipList();

    }

    @Override
    public void decreaseVipCount(Long id) {
        VipListMapper.decreaseVipCount(id);
    }


//     获取会员的会员卡ID
    @Override
    public Long getCardIdByMemberId(Long memberId) {
        return VipListMapper.getCardIdByMemberId(memberId);
    }

    @Override
    public void addSwipeRecord(Map<String, Object> swipeInfo) {
        VipListMapper.addSwipeRecord(swipeInfo);
    }

    @Override
    public int decreaseVipCountByMemberId(Long memberId) {
        return VipListMapper.decreaseVipCountByMemberId(memberId);
    }

}
