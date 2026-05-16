package com.pwy.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

//添加考试需要的参数
@Data
public class AddExam {

    private  String courseId;

    private String topic;

    private List<String> questionIds;

    private Double passingScore;

    private Boolean isOrder;

    private Integer duration;

    private Integer maxAttempt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
