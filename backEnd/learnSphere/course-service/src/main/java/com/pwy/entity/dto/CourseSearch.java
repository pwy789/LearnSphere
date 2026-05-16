package com.pwy.entity.dto;

import lombok.Data;
//接收课程搜索条件(教师端)
@Data
public class CourseSearch {
    private Integer page;

    private Integer pageSize;

    private String name;

    private Integer subCategoryId;

    private Short status;

    //排序属性
    private String field;
    //排序规则
    private String sort;
}
