package com.pwy.feign;

import cn.hutool.core.bean.BeanUtil;
import com.pwy.entity.TeacherVo;
import com.pwy.entity.pojo.Teacher;
import com.pwy.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feign/teacher")
public class TeacherFeign {
    @Autowired
    private TeacherService teacherService;

    @GetMapping("/getById/{id}")
    public TeacherVo getById(@PathVariable Integer id){
        Teacher teacher = teacherService.getById(id);
        if(teacher==null) return  null;
       return BeanUtil.copyProperties(teacher,TeacherVo.class);
    }
    @GetMapping("/batchGet")
    public List<TeacherVo> batchGetByIds(@RequestParam("ids") List<Integer> ids){
        List<Teacher> teachers = teacherService.listByIds(ids);
        if(teachers==null) return null;
        return BeanUtil.copyToList(teachers,TeacherVo.class);
    }
}
