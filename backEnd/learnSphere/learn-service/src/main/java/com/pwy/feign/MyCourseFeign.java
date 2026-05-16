package com.pwy.feign;


import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.pwy.entity.ToMyCourseDto;
import com.pwy.entity.pojo.MyCourse;
import com.pwy.service.MyCourseService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RequestMapping("/feign/learn")
@RestController
public class MyCourseFeign {

    @Resource
    private MyCourseService myCourseService;
    //判断用户是否库中拥有指定的课程
    @GetMapping("/isHaveCourse")
   public boolean isHaveCourse(@RequestParam("studentId") String studentId, @RequestParam("courseId") String courseId){
        LambdaQueryWrapper<MyCourse> lqw=new LambdaQueryWrapper<>();
        lqw.eq(MyCourse::getCourseId,courseId);
        lqw.eq(MyCourse::getStudentId,studentId);
        MyCourse course = myCourseService.getOne(lqw);
        return course!=null;
    }
    //将课程添加至"我的课程"表中
    @PostMapping("/toWarehouse")
    public void addToWarehouse(@RequestBody ToMyCourseDto dto){
        MyCourse myCourse = BeanUtil.copyProperties(dto, MyCourse.class);
        myCourse.setStorageTime(LocalDateTime.now());
        myCourseService.save(myCourse);
    }
    //将课程从"我的课程表"中移除
    @DeleteMapping("/remove")
    public void removeFromWarehouse(@RequestBody Map<String,String> removeOption){
        String studentId = removeOption.get("studentId");
        String courseId = removeOption.get("courseId");
        LambdaQueryWrapper<MyCourse> lqw=new LambdaQueryWrapper<>();
        lqw.eq(MyCourse::getStudentId,studentId);
        lqw.eq(MyCourse::getCourseId,courseId);
        boolean isRemoveSuccess = myCourseService.remove(lqw);
        if(!isRemoveSuccess) throw new RuntimeException("移除课程失败");

    }

}
