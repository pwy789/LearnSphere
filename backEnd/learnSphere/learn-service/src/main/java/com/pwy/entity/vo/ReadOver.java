package com.pwy.entity.vo;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.pwy.enums.QuestionTypeEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//阅卷返回实体类
@Data
public class ReadOver {
    private String id;

    private String content;

    private QuestionTypeEnum questionType;

    private String courseId;

    private Integer teacherId;

    private String questionUrl;

    private BigDecimal score; //当前题目分值

    private BigDecimal getScore; //得分

    private String answer; //标准答案

    private String answerUrl;

    private String analysis;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private String speak;

    private String speakId; //回答id

    private Integer sortOrder;

}
