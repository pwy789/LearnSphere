package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.dto.TeacherSearch;
import com.pwy.entity.pojo.Teacher;


public interface TeacherService extends IService<Teacher> {

    Result getPersonInfo();


    Result getTeacherList(PaginationRequest<TeacherSearch> request);

    Result UpdateTeacherInfo(Teacher teacher);

    Result addTeacher(Teacher teacher);

    Result getHotTeacher();

    Result getTeacherDetail(String id);


}
