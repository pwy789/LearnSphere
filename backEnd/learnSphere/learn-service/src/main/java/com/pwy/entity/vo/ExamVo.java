package com.pwy.entity.vo;


import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//查询教师的考试
@Data
public class ExamVo {
    private String id;

    private String topic;

    private String courseName;

    private String coverUrl;

    private Integer teacherId;

    private String teacherName;

    private String courseId;

    private BigDecimal total;

    private Double passingScore;

    private Short status;

    private Integer attemptLimit;

    private Boolean isOrder;

    private String reason;

    private Integer duration;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
