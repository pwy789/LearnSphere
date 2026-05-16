package com.pwy.clients;

import com.pwy.entity.ToMyCourseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(value = "LearnService",path = "/feign/learn")
public interface LearnClient {
    //判断用户是否库中拥有指定的课程
    @GetMapping("/isHaveCourse")
    boolean isHaveCourse(@RequestParam("studentId") String studentId,@RequestParam("courseId") String courseId);
    //将课程添加至"我的课程"表中
    @PostMapping("/toWarehouse")
    void addToWarehouse(@RequestBody ToMyCourseDto dto);
    //将课程从"我的课程表"中移除
    @DeleteMapping("/remove")
    void removeFromWarehouse(@RequestBody Map<String,String> removeOption);
}
