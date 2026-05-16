package com.pwy.controller;


import com.pwy.authorization.LearnSphereAuthorize;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.dto.TeacherSearch;
import com.pwy.entity.pojo.Teacher;
import com.pwy.service.TeacherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/teacher")
@RequiredArgsConstructor
public class TeacherController {
    private final TeacherService teacherService;

    //获取教师个人信息
    @GetMapping("/info")
    public Result getPersonInfo() {
        return teacherService.getPersonInfo();
    }
    @LearnSphereAuthorize(authorities = "teacher:list")
    //分页获取教师数据
    @PostMapping("/list")
    public Result getTeacherList(@RequestBody PaginationRequest<TeacherSearch> request) {
        return teacherService.getTeacherList(request);
    }
    @LearnSphereAuthorize(authorities = "teacher:info:update")
    //更新教师信息
    @PutMapping("/update")
    public Result UpdateTeacherInfo(@RequestBody Teacher teacher) {
        return teacherService.UpdateTeacherInfo(teacher);
    }
    @LearnSphereAuthorize(authorities = "teacher:add")
    //添加老师
    @PostMapping("/add")
    public Result addTeacher(@RequestBody Teacher teacher) {
        return teacherService.addTeacher(teacher);
    }

     //获取人气教师数据
     @GetMapping("/hot")
     public Result getHotTeacher(){
        return teacherService.getHotTeacher();
    }
     //获取教师详情信息(包含其所发布的课程)
     @GetMapping("/detail/{id}")
     public Result getTeacherDetail(@PathVariable String id){
         return teacherService.getTeacherDetail(id);
     }

}
