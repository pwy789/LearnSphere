package com.pwy.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

//课程详情信息
@Data
public class CourseDetail {
    private String id;

    private String name;

    private Integer mainCategoryId;

    private Integer subCategoryId;

    private String overview;

    private String preKnowledge;

    private String coverUrl;

    private BigDecimal price;

    private LocalDateTime startTime;

    private LocalDateTime createTime;

    private TeacherVo teacherInfo;
    //课程参与人数
    private Integer joinNumber;

    private Integer remarkCount;

    private List<OutlinesTitleVo> outlines;


}
