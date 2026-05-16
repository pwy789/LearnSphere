package com.pwy.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//远程调用之间传递的课程参数
@Data
public class CourseFeignVo {

    private String id;

    private String name;

    private String coverUrl;

    private BigDecimal price;

    private Integer teacherId;

    private LocalDateTime startTime;
}
