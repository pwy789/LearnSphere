package com.pwy.feign;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pwy.entity.StudentVo;
import com.pwy.entity.pojo.Student;
import com.pwy.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feign/student")
public class StudentFeign {
    @Autowired
    private StudentService studentService;

    //根据学生id获取学生数据
    @GetMapping("/getById/{id}")
    public StudentVo getStudentById(@PathVariable String id){
        Student student = studentService.getById(id);
        if(student==null) return null;
      return  BeanUtil.copyProperties(student,StudentVo.class);
    }
    @GetMapping("/batchGet")
    public List<StudentVo> batchGetStudentByIds(@RequestParam("ids")List<String> ids){
        List<Student> students = studentService.listByIds(ids);
        if(students==null||students.isEmpty()) return null;
        return BeanUtil.copyToList(students,StudentVo.class);
    }
    //根据学生手机号（账号）获取学生信息
    @GetMapping("/getByPhone/{phone}")
    public StudentVo getStudentByPhone(@PathVariable String phone){
        LambdaQueryWrapper<Student> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Student::getPhone,phone);
        Student student = studentService.getOne(lqw);
        if(student==null) return null;
        return  BeanUtil.copyProperties(student,StudentVo.class);
    }
}
