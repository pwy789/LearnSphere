package com.pwy.entity.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//大模型返回给用户的订单信息
@Data
public class OrderAIVo {
    //订单号
    private String orderNo;
    //购买课程
    private String courseName;
    //支付方式
    private String payWay;
    //价格
    private BigDecimal price;
    //订单状态
    private String OrderStatus;
    //订单创建时间
    private LocalDateTime createTime;
    //订单支付时间
    private LocalDateTime payTime;
    //订单退款时间
    private LocalDateTime refundTime;
    //退款原因
    private String refundReason;

}
