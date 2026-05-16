package com.pwy.entity.other;

import com.pwy.enums.QuestionTypeEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

//获取考试的题目以及用户所答的内容
@Data
public class QuesSpeak {

    private String id; //题目id

    private String content; //题目主题

    private QuestionTypeEnum questionType; //题目类型

    private String questionUrl; //题目附图url

    private BigDecimal score; //题目分值

    private Integer sortOrder; //题目序号
    //用户的回答
    private String speak;

    private Map<String,Object> metadata;
}
