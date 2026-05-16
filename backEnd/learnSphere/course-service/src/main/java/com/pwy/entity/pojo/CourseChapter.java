package com.pwy.entity.pojo;

import lombok.Data;
import lombok.NoArgsConstructor;

//课程章
@Data
@NoArgsConstructor
public class CourseChapter {
    private String id;

    private String title;

    private String courseId;

    private Integer sort;

    public  CourseChapter(String title,String courseId,Integer sort){
        this.title=title;
        this.courseId=courseId;
        this.sort=sort;
    }
}
