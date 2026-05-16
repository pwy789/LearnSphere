package com.pwy.entity.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//确认订单页面展示的课程信息
@Data
public class CourseConfirmOrder {
    private String id;

    private String name;

    private String coverUrl;

    private BigDecimal price;

    private LocalDateTime startTime;

    private String teacherName;

    private String school;

}
