package com.pwy.entity.dto;

import com.pwy.entity.SortRule;
import lombok.Data;
//教师题库页查询题库条件
@Data
public class QueryQuestions {

    private String courseId; //课程id

    private String questionContent; //题目内容

    private String questionType; //题目类型

    private SortRule sortRule;
}
