package com.pwy.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExamRecordsVo {

    private String id;

    private String examId;


    private String answerer; //答题人昵称

    private Short status;

    private String score; //最终成绩

    private LocalDateTime startTime;

    private LocalDateTime submitTime;

}
