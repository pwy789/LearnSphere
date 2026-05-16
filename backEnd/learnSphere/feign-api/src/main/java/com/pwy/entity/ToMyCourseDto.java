package com.pwy.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//远程调用,将课程添加至我的课程表中需要传递的参数
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ToMyCourseDto {
    private String courseId;

    private String studentId;
}
