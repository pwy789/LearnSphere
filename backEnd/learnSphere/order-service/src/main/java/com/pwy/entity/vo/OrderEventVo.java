package com.pwy.entity.vo;

import lombok.Data;

//实时订单事件实体
@Data
public class OrderEventVo {
    //订单id
    private String orderId;
    //订单号
    private String orderNo;
    //用户id
    private String userId;
    //用户名
    private String userName;
    //课程id
    private String courseId;
    //课程
    private String courseName;
    //价格
    private Long price;
    //行为
    private String operation;

}
