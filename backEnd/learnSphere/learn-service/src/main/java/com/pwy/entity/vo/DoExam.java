package com.pwy.entity.vo;

import com.pwy.entity.other.QuesSpeak;
import com.pwy.entity.pojo.Exam;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
@Data
public class DoExam {

    private Exam examBase;

    private List<QuesCateDo> questionList;
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class QuesCateDo{
        private String type;

        private List<QuesSpeak> questions;
    }

    private LocalDateTime startTime;
}
