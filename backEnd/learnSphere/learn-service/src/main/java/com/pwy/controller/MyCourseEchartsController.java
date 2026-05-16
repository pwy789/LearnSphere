package com.pwy.controller;

import com.pwy.common.Result;
import com.pwy.entity.vo.JoinNumberRecentlyEcharts;
import com.pwy.repository.MyCourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequestMapping("/myCourse/echarts")
@RestController
public class MyCourseEchartsController {

    @Autowired
    private MyCourseRepository myCourseRepository;
    //查询近三日某个课程的参与人数
    @GetMapping("/recently/joinNumber")
    public Result getRecentlyJoinNumber(@RequestParam("courseId") String courseId) {
        List<JoinNumberRecentlyEcharts> joinNumberRecently = myCourseRepository.getJoinNumberRecently(courseId);
        return Result.success(joinNumberRecently);
    }
}
