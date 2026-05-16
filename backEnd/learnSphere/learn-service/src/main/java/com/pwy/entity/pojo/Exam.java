package com.pwy.entity.pojo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.pwy.enums.ExamStatusEnum;
import lombok.Data;

/**
 * 考试基本信息表
 * @TableName exam
 */
@Data
public class Exam implements Serializable {
    /**
     * 主键id
     */
    private String id;

    /**
     * 发布考试人id
     */
    private Integer teacherId;

    /**
     * 考试课程id
     */
    private String courseId;

    /**
     * 考试主题
     */
    private String topic;

    /**
     * 总分
     */
    private BigDecimal total;

    /**
     * 及格线
     */
    private Double passingScore;


    private ExamStatusEnum status;

    /**
     * 最大重考次数
     */
    private Integer attemptLimit;

    /**
     * 题目是否有序 0:无序 1:有序
     */
    private Boolean isOrder;

    /**
     * 试卷不通过原因
     */

    private String reason;
    /**
     * 考试时长
     */
    private Integer duration;

    /**
     * 考试开始时间
     */
    private LocalDateTime startTime;

    /**
     * 考试结束时间
     */
    private LocalDateTime endTime;

    /**
     * 考试创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 考试更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private static final long serialVersionUID = 1L;
}