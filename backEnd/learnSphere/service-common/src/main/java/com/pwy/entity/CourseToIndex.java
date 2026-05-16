package com.pwy.entity;

import lombok.Data;

import java.math.BigDecimal;


//索引库中的课程信息
@Data
public class  CourseToIndex{

    private String id;

    private String name;

    private Integer mainCategoryId;

    private Integer subCategoryId;

    private String coverUrl;

    private Integer joinNumber;

    private Integer remarkCount;

    private String overview;

    private String teacherId;

    private String teacherName;

    private String avatar;

    private String school;

    private BigDecimal price;

    private String startTime;

    private String createTime;

}
