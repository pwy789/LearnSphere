package com.pwy.entity.dto;

import lombok.Data;

import java.time.LocalDate;

//查询我的订单参数
@Data
public class OrderQueryDto {
    private String orderNo; //订单号

    private LocalDate startTime; //订单创建起始时间

    private LocalDate endTime;   //订单创建结束时间

    private Short status; //订单状态
}
