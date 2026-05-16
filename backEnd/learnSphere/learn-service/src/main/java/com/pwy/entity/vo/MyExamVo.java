package com.pwy.entity.vo;

import com.pwy.entity.pojo.Exam;
import com.pwy.entity.pojo.ExamRecords;
import lombok.Data;

import java.util.List;

//学生端查询我的考试
@Data
public class MyExamVo {

    private Exam exam;
    //考试记录
    private List<ExamRecords> records;
}
