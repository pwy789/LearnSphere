package com.pwy.entity.dto;

import lombok.Data;
//搜索草稿查询条件
@Data
public class DraftSearchCondition {
    private Integer page;

    private Integer pageSize;

    private String name;

    private String subCategoryId;
}
