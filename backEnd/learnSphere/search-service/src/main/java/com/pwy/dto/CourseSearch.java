package com.pwy.dto;

import lombok.Data;

import java.util.List;

//条件搜索课程类
@Data
public class CourseSearch {

    private List<order> sorts;


    private Integer mainCategoryId;

    private Integer subCategoryId;
    @Data
   public static class order{
        private String field;
        private String order;
    }
}

