package com.pwy.entity.vo;

import com.pwy.entity.pojo.Exam;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ExamBaseEcharts {

    private Exam exam;

    private List<queTypeItem> queTypeItems;
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class queTypeItem{
        private String type; //题目类型

        private Integer count; //题目数量

        private BigDecimal total; //题目总分值
    }
}
