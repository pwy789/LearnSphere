package com.pwy.controller;

import com.pwy.common.Result;
import com.pwy.repository.AdminRepository;
import com.pwy.repository.StudentRepository;
import com.pwy.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/userStatistics")
public class UserStatisticsController {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private StudentRepository studentRepository;

    //渲染“系统用户”部分数据
    @GetMapping("/sysUsers")
    public Result getSysUsers() {
        Map<String,Long> statisticsMap = new HashMap<>();

        CompletableFuture<Long> adminFuture=CompletableFuture.supplyAsync(()-> adminRepository.selectCount(null));
        CompletableFuture<Long> teacherFuture = CompletableFuture.supplyAsync(() -> teacherRepository.selectCount(null));
        CompletableFuture<Long> studentFuture = CompletableFuture.supplyAsync(() -> studentRepository.selectCount(null));
        CompletableFuture.allOf(adminFuture,teacherFuture,studentFuture).join();
        Long adminCount = adminFuture.join();
        Long teacherCount = teacherFuture.join();
        Long studentCount = studentFuture.join();
        statisticsMap.put("admin",adminCount);
        statisticsMap.put("teacher",teacherCount);
        statisticsMap.put("student",studentCount);
        statisticsMap.put("total",adminCount+teacherCount+studentCount);
        return Result.success(statisticsMap);
    }

}
