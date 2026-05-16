package com.pwy.entity.dto;

import lombok.Data;

@Data
//接收课程搜索条件(管理员端)
public class SearchCondition {
    private String name;

    private String subCategoryId;

    private String teacherId;

    private Integer page;

    private Integer pageSize;

    private String field;

    private String sort;

    private Short status;
}
