package com.pwy.clients;

import com.pwy.entity.StudentVo;
import com.pwy.entity.TeacherVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "UserService",path = "/feign")
public interface UserClient {
    //根据教师id获取教师数据
    @GetMapping("/teacher/getById/{id}")
    TeacherVo getTeacherById(@PathVariable Integer id);
    //批量获取教师信息
    @GetMapping("/teacher/batchGet")
    List<TeacherVo> batchGetTeacherByIds(@RequestParam("ids")List<Integer> ids);

    //根据学生id获取学生数据
    @GetMapping("/student/getById/{id}")
    StudentVo getStudentById(@PathVariable String id);

    //批量获取学生数据
    @GetMapping("/student/batchGet")
    List<StudentVo> batchGetStudentByIds(@RequestParam("ids")List<String> ids);
    //根据学生手机号（账号）获取学生信息
    @GetMapping("/student/getByPhone/{phone}")
    StudentVo getStudentByPhone(@PathVariable String phone);
}
