package com.pwy.entity.other;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExamStatusJob {

    private String examId; //考试id

    private LocalDateTime executeTime;  //执行时间
}
