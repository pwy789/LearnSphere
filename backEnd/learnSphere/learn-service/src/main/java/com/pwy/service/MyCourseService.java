package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.Result;
import com.pwy.entity.dto.StudentDetailDto;
import com.pwy.entity.pojo.MyCourse;

public interface MyCourseService extends IService<MyCourse> {


    Result addFreeCourseToWarehouse(String courseId);

    Result returnCourseStatusForUser(String courseId);

    void insertToWareHouse(String courseId);

    Result getMyCourse(Integer page, Integer pageSize, String search);

    Result getMyCourseDetail(String courseId);

    Result saveProgress(MyCourse myCourse);

    Result getProgress(String courseId);

    Result getStudentCourses(StudentDetailDto dto);

}
