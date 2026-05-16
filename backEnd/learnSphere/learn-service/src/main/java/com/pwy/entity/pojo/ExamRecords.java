package com.pwy.entity.pojo;

import com.pwy.enums.ExamRecordsStatusEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//考试记录实体类
@Data
public class ExamRecords {

    private String id;

    private String examId;

    private String userId;

    private ExamRecordsStatusEnum status; //作答状态

    private BigDecimal score; //得分

    private LocalDateTime startTime;

    private LocalDateTime submitTime;

    private LocalDateTime readOverTime;
}
