package com.pwy.entity.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//学生个人中心查询订单实体
@Data
public class OrderQueryForStudent {
    //主键id
    private String id;
    //订单号
    private String orderNo;

    private Short payWay;

    private BigDecimal price;

    private Short status;

    private LocalDateTime createTime;

    private LocalDateTime payTime;

    private String courseName;

}
