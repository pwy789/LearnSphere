package com.pwy.entity.vo;

import com.pwy.entity.pojo.Course;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//课程基本信息及其教师基本信息
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseTeacherBase {
    private Course courseInfo;

    private String teacherName;

    private String school;
}
