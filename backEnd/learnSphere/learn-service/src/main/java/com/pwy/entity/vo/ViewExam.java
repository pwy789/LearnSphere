package com.pwy.entity.vo;

import com.pwy.entity.other.QuesView;
import com.pwy.entity.pojo.Exam;
import com.pwy.entity.pojo.ExamRecords;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

//查询考试记录实体类
@Data
public class ViewExam {

    private Exam examBase;

    private List<QuesCateView> questionList;

    private ExamRecords record; //当前考试记录

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class QuesCateView{
        private String type;

        private List<QuesView>  questions;
    }
}
