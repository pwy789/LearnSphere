package com.pwy.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pwy.common.Result;
import com.pwy.entity.pojo.Exam;
import com.pwy.entity.pojo.ExamRecords;
import com.pwy.entity.vo.*;
import com.pwy.enums.ExamRecordsStatusEnum;
import com.pwy.enums.QuestionTypeEnum;
import com.pwy.repository.ExamRepository;
import com.pwy.utils.SecurityContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExamEchartsService {
    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private ExamRecordsService examRecordsService;
    public Result examBase(String examId) {
        Exam exam = examRepository.selectById(examId); //考试基本信息
        if(exam==null) return Result.error("考试不存在！");
        ExamBaseEcharts echarts = new ExamBaseEcharts();
        echarts.setExam(exam);
        //查询考试的题型分布
        List<ExamBaseEcharts.queTypeItem> items=new ArrayList<>();
        List<GetQues> ques = examRepository.getQueBase(examId);
        Map<QuestionTypeEnum, List<GetQues>> queGroup = ques.stream().collect(Collectors.groupingBy(que -> que.getQueBase().getQuestionType()));
        for (Map.Entry<QuestionTypeEnum, List<GetQues>> entry : queGroup.entrySet()) {
            QuestionTypeEnum type = entry.getKey();
            List<GetQues> records = entry.getValue();
            BigDecimal total = new BigDecimal(0L);
            for (GetQues record : records) {
                total=total.add(record.getQueBase().getScore());
            }
            items.add(new ExamBaseEcharts.queTypeItem(type.getName(),records.size(),total));
        }
        echarts.setQueTypeItems(items);
        return Result.success(echarts);
    }

    public Result myExamRecord(String examId) {
        String studentId = SecurityContext.getUser().getId();
        LambdaQueryWrapper<ExamRecords> lqwER=new LambdaQueryWrapper<>();
        lqwER.eq(ExamRecords::getExamId,examId);
        lqwER.eq(ExamRecords::getUserId,studentId);
        lqwER.eq(ExamRecords::getStatus, ExamRecordsStatusEnum.COMPLETED); //获取已完成的考试
        lqwER.orderByAsc(ExamRecords::getStartTime);
        List<ExamRecords> records = examRecordsService.list(lqwER);
        if(records.isEmpty()){
            return Result.success();
        }
        MyExamRecordsEcharts echarts=new MyExamRecordsEcharts();
        echarts.setRecords(records);
        List<String> queTypes = null; //该考试下包含的题目类型
        List<MyExamRecordsEcharts.QueTypeGetScore> data=new ArrayList<>();
        //获取每一次考试记录的每种题型的得分情况
            for (int i=0;i<records.size();i++) {
            List<ReadOver> userAnswer = examRepository.readOver(examId, records.get(i).getId()); //该考试记录下用户的答题
            if(queTypes==null){
                queTypes=userAnswer.stream().map(r->r.getQuestionType().getName()).distinct().toList();
                echarts.setQueTypes(queTypes);
            }
            Map<QuestionTypeEnum, List<ReadOver>> groupByQueType = userAnswer.stream().collect(Collectors.groupingBy(ReadOver::getQuestionType));
            List<BigDecimal> scores=new ArrayList<>();
            for (int i1 = 0; i1 < queTypes.size(); i1++) {
                scores.add(null);
            }
            for (Map.Entry<QuestionTypeEnum, List<ReadOver>> entry : groupByQueType.entrySet()) {
                QuestionTypeEnum type = entry.getKey();
                List<ReadOver> value = entry.getValue();
                BigDecimal total = new BigDecimal(0L);
                for (ReadOver readOver : value) {
                    BigDecimal getScore = readOver.getGetScore(); //得分
                    if(getScore!=null){
                        total=total.add(getScore);
                    }
                }
                scores.set(queTypes.indexOf(type.getName()),total);
            }
            data.add(new MyExamRecordsEcharts.QueTypeGetScore("第"+(i+1)+"次考试",scores));
        }
        echarts.setQueTypeGetScore(data);
        return Result.success(echarts);
    }

    public Result passNumber(String examId) {
        Exam exam = examRepository.selectById(examId);
        if(exam==null) return Result.error("考试不存在！");
        Double passingScore = exam.getPassingScore();//考试及格线

        ExamPassEcharts echarts = examRepository.getExamPassEcharts(examId, passingScore);
        return Result.success(echarts);
    }
}
