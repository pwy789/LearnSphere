package com.pwy.controller;

import com.pwy.common.Result;
import com.pwy.entity.pojo.Course;
import com.pwy.repository.CategoryRepository;
import com.pwy.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/courseStatistics")
public class CourseStatisticsController {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CourseRepository courseRepository;

    //渲染“课程分类”部分数据
    @GetMapping("/sysCategory")
    public Result getSysCategory() {
        List<Map<String, Integer>> sysCategoryStatistics = categoryRepository.getSysCategoryStatistics();
        Map<String, Integer> statusMap = new HashMap<>();
        if (sysCategoryStatistics != null && !sysCategoryStatistics.isEmpty()) {
            statusMap = sysCategoryStatistics.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toMap(
                            // key：name → String 类型
                            map ->  String.valueOf(map.get("name")) ,

                            // value：courseCount → Integer 类型
                            map -> {
                                Object countObj = map.get("courseCount");
                                return countObj == null ? 0 : Integer.parseInt(countObj.toString());
                            },

                            // 重复key覆盖
                            (oldV, newV) -> newV
                    ));
        }
        return Result.success(statusMap);
    }
    //渲染“热门课程”部分数据
    @GetMapping("/sysHotCourses")
    public Result getSysHotCourses() {
        List<Course> hotCourses= courseRepository.getSysHotCourseStatistics();
        return Result.success(hotCourses);
    }
}
