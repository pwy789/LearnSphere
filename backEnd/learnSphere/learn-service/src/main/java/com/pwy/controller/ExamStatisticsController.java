package com.pwy.controller;

import com.pwy.common.Result;
import com.pwy.enums.ExamStatusEnum;
import com.pwy.repository.ExamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequestMapping("/examStatistics")
@RestController
public class ExamStatisticsController {
     @Autowired
     private ExamRepository examRepository;
    //渲染“系统考试”部分数据
    @GetMapping("/sysExams")
    public Result getSysExams(){
        Map<String,Object> statisticsMap = new HashMap<>();

        // 查询今日考试
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(23, 59, 59);


        List<Map<String, Object>> todayExamStatistic = examRepository.getTodayExamStatistics(todayStart, todayEnd);

        // 初始化默认值（没有数据时也显示0）
        statisticsMap.put("todayExams", 0);
        statisticsMap.put(String.valueOf(ExamStatusEnum.NOT_START.getCode()), 0);
        statisticsMap.put(String.valueOf(ExamStatusEnum.IN_PROGRESS.getCode()), 0);
        statisticsMap.put(String.valueOf(ExamStatusEnum.TERMINATE.getCode()), 0);

        // 如果为空直接返回
        if(todayExamStatistic == null || todayExamStatistic.isEmpty()){
            return Result.success(statisticsMap);
        }

        int todayTotal = 0;
        // 遍历 List 里面的每一个 Map（status, examCount）
        for (Map<String, Object> map : todayExamStatistic) {
            Object statusObj = map.get("status");
            Object countObj = map.get("examCount");

            if (statusObj == null || countObj == null) {
                continue;
            }

            String statusKey = String.valueOf(statusObj);
            int count = Integer.parseInt(String.valueOf(countObj));

            // 放入状态数量
            statisticsMap.put(statusKey, count);
            todayTotal += count;
        }

        // 今日考试总数
        statisticsMap.put("todayExams", todayTotal);

        return Result.success(statisticsMap);

    }

}
