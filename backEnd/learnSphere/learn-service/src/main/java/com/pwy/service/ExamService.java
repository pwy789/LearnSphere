package com.pwy.service;

import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.dto.*;
import com.pwy.entity.pojo.Exam;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDateTime;
import java.util.List;

/**
* @author 彭文宇
* @description 针对表【exam(考试基本信息表)】的数据库操作Service
* @createDate 2025-09-19 18:03:03
*/
public interface ExamService extends IService<Exam> {

    Result addExam(AddExam addExam);

    Result queryMyExam(PaginationRequest<QueryExam> request);

    Result getQuestion(String examId);

    Result searchExam(PaginationRequest<SearchExam> request);

    Result review(ReviewParams params);

    Result reviewAgain(ReviewParams params);

    Result publish(String examId);

    Result updateExamDate(String examId, LocalDateTime startTime, LocalDateTime endTime);

    Result getMyExam(String courseId, Short examStatusEnum);

    Result doExam(String recordId, String examId);


    Result tryExam(String examId, String courseId);

    Result saveExam(List<QueAnswer> queAnswers, String recordId);

    Result submitExam(List<QueAnswer> queAnswers, String recordId);

    Result readOver(String recordId);

    Result submitReadOver(String recordId, List<QueReadOverItem> queReadOverItems);

    Result viewExam(String examId,String recordId);
}
