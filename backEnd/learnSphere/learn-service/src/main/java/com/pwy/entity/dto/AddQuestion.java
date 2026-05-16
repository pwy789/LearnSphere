package com.pwy.entity.dto;

import com.pwy.entity.other.ChoiceOptions;
import com.pwy.enums.QuestionTypeEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

//添加一个题目
@Data
public class AddQuestion {
    private String id;

    private String content;

    private String courseId;

    private QuestionTypeEnum questionType;

    private BigDecimal score;

    private String questionUrl;

    private String answerUrl;

    private List<ChoiceOptions> choiceOptions;

    private String answer;

    private String analysis;
}
