package com.pwy.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderFeignVo {
    //订单号
    private String orderNo;

    private Short payWay;

    private BigDecimal price;

    private Short status;

    private LocalDateTime createTime;

    private LocalDateTime payTime;

    private LocalDateTime refundTime;

    private String courseId;

    private String refundReason; //退款原因

    private Short isDel; //逻辑删除字段
}
