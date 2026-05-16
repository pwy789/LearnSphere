package com.pwy.entity.dto;

import com.pwy.entity.SortRule;
import lombok.Data;
//查询考试需要的参数
@Data
public class QueryExam {

    private String courseId; //课程id

    private String topic; //考试主题

    private Short status; //考试状态

    private SortRule sortRule;
}
