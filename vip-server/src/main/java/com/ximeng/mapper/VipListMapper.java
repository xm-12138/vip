package com.ximeng.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface VipListMapper {

//    添加会员
    void addVipList(Map<String, Object> vipInfo);
    void addCar(Map<String, Object> carInfo);
    void addMembershipCard(Map<String, Object> cardInfo);


    @Select("SELECT m.*, c.license_plate as car, mc.remaining_times as remainingTimes, mc.card_type as cardType " +
            "FROM member m " +
            "LEFT JOIN car c ON m.id = c.member_id " +
            "LEFT JOIN membership_card mc ON m.id = mc.member_id")
    List<Map> getVipList();

    @Select("SELECT COUNT(*) FROM member")
    Integer getVipListCount();



    // 搜索
    @Select("SELECT m.*, c.license_plate as car, mc.remaining_times as remainingTimes, mc.card_type as cardType " +
            "FROM member m " +
            "LEFT JOIN car c ON m.id = c.member_id " +
            "LEFT JOIN membership_card mc ON m.id = mc.member_id " +
            "WHERE m.name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR m.phone LIKE CONCAT('%', #{keyword}, '%') " +
            "OR c.license_plate LIKE CONCAT('%', #{keyword}, '%') " +
            "OR m.remark LIKE CONCAT('%', #{keyword}, '%')")
    List<Map> searchVipList(@Param("keyword") String keyword);
    // 分页获取会员列表
    @Select("SELECT m.*, c.license_plate as car, mc.remaining_times as remainingTimes, mc.card_type as cardType " +
            "FROM member m " +
            "LEFT JOIN car c ON m.id = c.member_id " +
            "LEFT JOIN membership_card mc ON m.id = mc.member_id " +
            "LIMIT #{offset}, #{limit}")
    List<Map> getVipListByPage(@Param("offset") int offset, @Param("limit") int limit);

    // 减少会员卡次数
    @Update("update membership_card set remaining_times = remaining_times - 1 where id = #{id}")
    void decreaseVipCount(Long id);


//    123
    // 查询会员对应的会员卡ID
    @Select("SELECT id FROM membership_card WHERE member_id = #{memberId}")
    Long getCardIdByMemberId(@Param("memberId") Long memberId);

    // 添加划卡记录
    @Insert("INSERT INTO card_swiping_records (card_id, remarks, image_path) VALUES (#{cardId}, #{remark}, #{imageUrl})")
    void addSwipeRecord(Map<String, Object> swipeInfo);

    // 减少会员卡次数并返回影响行数
    @Update("UPDATE membership_card SET remaining_times = remaining_times - 1 WHERE member_id = #{memberId} AND remaining_times > 0")
    int decreaseVipCountByMemberId(@Param("memberId") Long memberId);

    /**
     * 会员充值
     * @param rechargeInfo 充值信息
     */
    void rechargeVip(Map<String, Object> rechargeInfo);
}
