package com.pwy.entity.vo;

import com.pwy.entity.CourseToIndex;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

//课程搜索页返回的结果
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseSearchVo {

    private List<CourseToIndex> courses;

    private List<TeacherSearchVo> teachers;
}
