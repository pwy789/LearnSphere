package com.pwy.entity.vo;

import lombok.Data;
//考试及格echarts
@Data
public class ExamPassEcharts {

    private Integer total; //考试总次数

    private Integer passCount; //及格次数

    private Double maxScore; //最高分

    private Double minScore; //最低分
}
