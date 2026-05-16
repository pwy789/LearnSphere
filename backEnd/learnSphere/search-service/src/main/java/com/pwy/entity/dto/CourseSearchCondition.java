package com.pwy.entity.dto;

import lombok.Data;
//接收课程搜索页传递过来的搜索条件
@Data
public class CourseSearchCondition {
    //关键词
    private String keyword;

    //课程阶段 0 查看全部 1 查看正在进行的 2查看即将开始的
    private String stage;
}
