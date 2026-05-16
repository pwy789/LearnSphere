package com.pwy.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

//Redis中缓存的课程信息
@Data
public class CourseToCache {
    private String id;

    private String name;

    private String mainCategoryId;

    private String subCategoryId;

    private String overview;

    private String preKnowledge;

    private String coverUrl;

    private BigDecimal price;

    private String startTime;

    private Integer joinNumber;

    private String remarkCount;

    private Integer teacherId;

    private String teacherName;

    private String avatar;


    private String school;

    private List<OutlinesTitleVo> outlines;
}
