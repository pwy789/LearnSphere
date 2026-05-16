package com.pwy.entity.vo;

import com.pwy.entity.pojo.ExamRecords;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class MyExamRecordsEcharts {

    private List<ExamRecords> records;

    private List<String> queTypes;

    private List<QueTypeGetScore>  queTypeGetScore;
    @Data
    @AllArgsConstructor
    public static class QueTypeGetScore{
        private String recordName; //考试记录名称(第x次考试)

        private List<BigDecimal> scores;
    }
}
