package com.pwy.controller;


import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.common.PaginationRequest;

import com.pwy.common.Result;
import com.pwy.entity.dto.ExamRecordQuery;
import com.pwy.enums.ExamRecordsStatusEnum;
import com.pwy.service.ExamRecordsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/examRecords")
public class ExamRecordsController {

    @Autowired
    private ExamRecordsService examRecordsService;
    //分页获取考试记录
    @PostMapping("/listRecords")
    public Result listRecords(@RequestBody PaginationRequest<ExamRecordQuery> request){
        request.check();
        Short status = request.getCondition().getStatus();
        if(status!=-1){
        if(!ExamRecordsStatusEnum.legal(status)) return Result.error("考试记录状态不合法！");
        }

        String examId = request.getCondition().getExamId();
        if(StringUtils.isBlank(examId)) return Result.error("请选择考试！");
        return examRecordsService.listRecords(request);
    }
    //查询某个考试下我的考试记录
    @GetMapping("/myExamRecord")
    public Result myExamRecord(@RequestParam String examId){
         return examRecordsService.myExamRecord(examId);
    }
}
