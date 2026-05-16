package com.pwy.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.clients.CourseClient;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.CourseFeignVo;
import com.pwy.entity.SortRule;
import com.pwy.entity.dto.*;
import com.pwy.entity.pojo.Exam;
import com.pwy.enums.ExamStatusEnum;
import com.pwy.service.ExamService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@RequestMapping("/exam")
@RestController
public class ExamController {
    @Autowired
    private ExamService examService;
    @Autowired
    private CourseClient courseClient;
    @PostMapping("/add")
    public Result addExam(@RequestBody AddExam addExam){
        String topic = addExam.getTopic().trim();
        if(StringUtils.isBlank(topic)){
            return Result.error("请输入考试主题！");
        }
        addExam.setTopic(topic);
        Double passingScore = addExam.getPassingScore();
        if(passingScore==null) return Result.error("及格线不能为空！");
        String passingScoreRegex="[1-9]\\d*(\\.\\d)?";
        if(!passingScore.toString().matches(passingScoreRegex)) return Result.error("及格线设置不合法，最多保留一位小数！");
        List<String> questionIds = addExam.getQuestionIds();
        if(questionIds==null||questionIds.isEmpty()) return Result.error("请选择考试题目！");
        LocalDateTime endTime = addExam.getEndTime();
        if(endTime==null) return Result.error("结束时间不能为空！");
        LocalDateTime startTime = addExam.getStartTime();
        if(startTime==null) return Result.error("开始时间不能为空！");
        Integer duration = addExam.getDuration(); //考试时长
        if(duration==null) return Result.error("考试时长不能为空！");
        if(startTime.plusMinutes(duration.longValue()).isAfter(endTime)) return Result.error("考试时长不应大于总时长！");
        Boolean isOrder = addExam.getIsOrder();
        if(isOrder==null) return Result.error("题目是否有序未给定！");
        CourseFeignVo course= courseClient.getById(addExam.getCourseId());
        if(course==null) return Result.error("课程不存在！");
        return  examService.addExam(addExam);
    }
    //查询教师的考试
    @PostMapping("/query")
    public Result queryMyExam(@RequestBody PaginationRequest<QueryExam> request){
     request.check();
        QueryExam condition = request.getCondition();
        SortRule sortRule = condition.getSortRule();
        if(sortRule!=null&&StringUtils.isNotBlank(sortRule.getSort())){
            sortRule.isSortLegal();
        }
        Short status = condition.getStatus();
        if (status!=null&&!ExamStatusEnum.isStatusLegal(status)) {
            return Result.error("考试状态值不合法！");
        }
        return examService.queryMyExam(request);
    }
    //获取考试题目
    @GetMapping("/getQuestion")
    public Result getQuestion(@RequestParam("examId") String examId){
        return examService.getQuestion(examId);
    }
    //查询考试（管理员）
    @PostMapping("/search")
    public Result searchExam(@RequestBody PaginationRequest<SearchExam> request){
        request.check();
        return examService.searchExam(request);
    }
    //审核考试
    @PostMapping("/review")
    public Result review(@RequestBody ReviewParams params){
        return examService.review(params);
    }
    //教师重新提交审核
    @PostMapping("/reviewAgain")
    public Result reviewAgain(@RequestBody ReviewParams params){
        return examService.reviewAgain(params);
    }
    //发布考试
    @PutMapping("/publish/{examId}")
    public Result publish(@PathVariable String examId){
        return examService.publish(examId);
    }
    //修改考试的开始时间以及结束时间
    @PutMapping("/updateExamDate")
    public Result updateExamDate(@RequestParam(value = "examId") String examId, @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime, @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")LocalDateTime endTime){
         if(startTime==null||endTime==null) return Result.error("请传递完整参数！");
         if(startTime.isAfter(endTime)) return Result.error("开始时间不应大于结束时间");
         return examService.updateExamDate(examId,startTime,endTime);
    }
    //学生获取其考试
    @GetMapping("/myExam")
    public Result getMyExam(@RequestParam(value = "courseId",required = false) String courseId,@RequestParam(value = "examStatus") Short examStatusEnum){
        return examService.getMyExam(courseId,examStatusEnum);
    }
    @GetMapping("/getById")
    //根据id获取考试的基本信息
    public Result getById(@RequestParam("examId") String examId){
        Exam exam = examService.getById(examId);
        return exam==null?Result.error("考试不存在！"):Result.success(exam);
    }
    //进入考试，获取考试试题
    @GetMapping("/doExam")
    public Result doExam(@RequestParam("recordId") String recordId,@RequestParam("examId") String examId){
         return examService.doExam(recordId,examId);
    }
    //尝试获取考试资格
    @GetMapping("/tryExam")
    public Result tryExam(@RequestParam("examId")String examId,@RequestParam("courseId") String courseId){
        return examService.tryExam(examId,courseId);
    }
    //保存考试答题记录
    @PostMapping("/save")
    public Result saveExam(@RequestBody List<QueAnswer> queAnswers,@RequestParam("recordId") String recordId){
        if(queAnswers==null||queAnswers.isEmpty()) return Result.error("请作答！");
        return examService.saveExam(queAnswers,recordId);
    }
    //提交考试
    @PostMapping("/submit")
    public Result submitExam(@RequestBody List<QueAnswer> queAnswers,@RequestParam("recordId") String recordId){
        if(queAnswers==null||queAnswers.isEmpty()) return Result.error("请作答！");
        return examService.submitExam(queAnswers,recordId);
    }
    //批阅考试(获取题目以及答题记录)
    @GetMapping("/readOver")
    public Result readOver(@RequestParam("recordId") String recordId){
        return examService.readOver(recordId);
    }
    //提交批阅
    @PostMapping("/readOver/submit")
    public Result submitReadOver(@RequestParam("recordId") String recordId,@RequestBody List<QueReadOverItem> queReadOverItems){
       if(StringUtils.isBlank(recordId)) return Result.error("请选择批阅的考试记录！");
       return examService.submitReadOver(recordId,queReadOverItems);
    }
    //查询考试记录
    @GetMapping("/viewExam")
    public Result viewExam(@RequestParam("examId") String examId,@RequestParam(value = "recordId",required = false) String recordId){
        return  examService.viewExam(examId,recordId);
    }

}
