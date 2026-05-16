package com.pwy.controller;

import com.pwy.common.Result;
import com.pwy.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
@RequestMapping("/echarts")
@RestController
public class CourseEchartsController {
    @Autowired
    private CourseRepository courseRepository;
    //查询指定课程近三日的评论人数
    @GetMapping("/recently/remarkCount")
    public Result getRecentlyRemarkCount(@RequestParam("courseId") String courseId) {
     return   Result.success(courseRepository.getRecentlyRemarkCount(courseId));
    }
}
