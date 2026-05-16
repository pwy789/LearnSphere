package com.pwy.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.common.Result;
import com.pwy.service.ExamEchartsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/exam/echarts")
public class ExamEchartsController {

    @Autowired
    private ExamEchartsService examEchartsService;
    //获取考试信息，包含题型分布
    @GetMapping("/examBase")
    public Result examBase(@RequestParam("examId")String examId){
        if(StringUtils.isBlank(examId)) return Result.error("请选择考试！");
        return examEchartsService.examBase(examId);
    }
    @GetMapping("/myExamRecord")
    public Result myExamRecord(@RequestParam("examId")String examId){
        if(StringUtils.isBlank(examId)) return Result.error("请选择考试！");
        return  examEchartsService.myExamRecord(examId);
    }
    //获取考试的及格数
    @GetMapping("/passNumber")
    public Result passNumber(@RequestParam("examId")String examId){
        return  examEchartsService.passNumber(examId);
    }
}
