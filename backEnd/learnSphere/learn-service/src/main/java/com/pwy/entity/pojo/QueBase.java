package com.pwy.entity.pojo;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.pwy.enums.QuestionTypeEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//题目基本类型实体类
@Data
public class QueBase {
    private String id;

    private String content;

    private QuestionTypeEnum questionType;

    private String courseId;

    private Integer teacherId;

    private String questionUrl;

    private BigDecimal score;

    private String answer; //标准答案

    private String answerUrl;

    private String analysis;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
