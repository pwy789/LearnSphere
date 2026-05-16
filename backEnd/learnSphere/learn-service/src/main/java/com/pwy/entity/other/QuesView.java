package com.pwy.entity.other;

import com.pwy.enums.QuestionTypeEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class QuesView {
    private String id; //题目id

    private String content; //题目主题

    private QuestionTypeEnum questionType; //题目类型

    private String questionUrl; //题目附图url

    private BigDecimal score; //题目分值

    private BigDecimal getScore;

    private Integer sortOrder; //题目序号
    //用户的回答
    private String speak;

    private String answer; //题目的标准答案

    private String answerUrl; //题目标准答案附图

    private String analysis; //题目解析

    private Map<String,Object> metadata;
}
