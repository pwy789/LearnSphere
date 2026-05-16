package com.pwy.entity.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderQueryForAdmin {
    private String id;

    private String orderNo;

    private String studentId;

    private String studentPhone;

    private String studentNickname;

    private String courseId;

    private String courseName;

    private BigDecimal price;

    private Short payWay;

    private Short status;

    private LocalDateTime createTime;

    private LocalDateTime payTime;

    private LocalDateTime refundTime;

    private String refundReason;
}
