package com.pwy.entity.pojo;

import lombok.Data;
//单/多选题选项实体
@Data
public class QueOptions {
    private String id;

    private String queId; //所属题目id

    private String content; //选项内容

    private Boolean isCorrect; //是否是正确答案

    private Integer sortOrder; //选项排序
}
