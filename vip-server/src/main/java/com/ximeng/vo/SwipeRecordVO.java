package com.ximeng.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SwipeRecordVO {
    private Integer id;
    private Integer cardId;
    private String cardType;        // 会员卡类型（计次卡/储值卡等）
    private String memberName;      // 会员姓名
    private String employeeName;    // 操作员工姓名（可为空）
    private String memberPhone;     // 会员手机号
    private LocalDateTime swipingTime; // 划卡时间
    private String remarks;         // 划卡备注
    private String imagePath;       // 图片路径
    private String licensePlate;    // 车牌号
    private String carModel;        // 车型
}