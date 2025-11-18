package com.ximeng.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VipUser {

    private int id;
    private String name;
    private String userName;
    private int phone;
    private String car;
    private int vipType;
    private String money;
    private int cishu;
    private String beiZhu;

}
