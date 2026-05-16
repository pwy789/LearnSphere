package com.pwy.entity;

import lombok.Data;

import java.time.LocalDateTime;

//教师详情页展示教师所发布的课程信息
@Data
public class CourseForTeacherPublish {

    private String id;

    private String name;

    private String coverUrl;

    private Long price;

    private LocalDateTime startTime;

    private Integer joinNumber;

    private Integer remarkCount;
}
