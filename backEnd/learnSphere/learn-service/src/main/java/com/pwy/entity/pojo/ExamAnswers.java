package com.pwy.entity.pojo;

import lombok.Data;

import java.math.BigDecimal;


//考试答题表
@Data
public class ExamAnswers {

    private String id;

    private String examId;

    private String recordId;

    private String queId;

    private String answer;

    private BigDecimal score; //得分
}
