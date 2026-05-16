package com.pwy.entity.vo;

import com.pwy.entity.other.QuestionCate;
import com.pwy.entity.pojo.Exam;
import lombok.Data;

import java.util.List;


//考试全部信息,包含考试的基本信息以及题目
@Data
public class ExamDetail {

    private Exam examBase;

    private List<QuestionCate> questionList;


}
