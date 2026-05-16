package com.pwy.entity.dto;

import lombok.Data;
//管理员查询考试使用
@Data
public class SearchExam {
    private String teacherId;

    private String courseId;

    private String topic;

    private Short status;
}
