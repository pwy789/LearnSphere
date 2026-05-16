package com.pwy.jobs;


import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.pwy.common.Result;
import com.pwy.constants.RabbitMqConstant;
import com.pwy.constants.RedisConstant;
import com.pwy.constants.XxlJobConstant;

import com.pwy.entity.pojo.Exam;
import com.pwy.entity.pojo.ExamRecords;
import com.pwy.enums.ExamRecordsStatusEnum;
import com.pwy.enums.ExamStatusEnum;
import com.pwy.repository.ExamRepository;
import com.pwy.service.ExamRecordsService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

//考试相关任务
@Slf4j
@Component
public class ExamJobs {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ExamRecordsService examRecordsService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Transactional
    @XxlJob(value = XxlJobConstant.ExamStatusQueryHandler)
    public void examStatusQuery() {
        Set<String> examIds = redisTemplate.opsForZSet().range(RedisConstant.UN_START_EXAM_ZSET_KEY, 0, 99);//最多取100条考试
        if (examIds == null || examIds.isEmpty()){
            return;
        }
        List<String> removeIds = new ArrayList<>(); //应该移除的id集合
        List<String> inProcessExamIds = new ArrayList<>(); //需要更新为进行中的考试id集合
        List<String> terminateExamIds = new ArrayList<>(); //需要更新为已结束的考试id集合
        List<Exam> exams = examRepository.selectBatchIds(examIds);
        for (Exam exam : exams) {
            LocalDateTime startTime = exam.getStartTime();//开始时间
            LocalDateTime endTime = exam.getEndTime();//结束时间
            LocalDateTime now = LocalDateTime.now();//现在
            if (now.isAfter(startTime) && now.isBefore(endTime)&&exam.getStatus().equals(ExamStatusEnum.NOT_START)){
                //考试已经开始了，将状态设置为进行中
                inProcessExamIds.add(exam.getId());
            } else if (now.isAfter(endTime)) {
                //考试已经结束，将状态设置为已结束并从ZSet中移除这个member
                terminateExamIds.add(exam.getId());
                removeIds.add(exam.getId());
            }
        }

        if(!inProcessExamIds.isEmpty()){
            Exam updateIng = new Exam();
            updateIng.setStatus(ExamStatusEnum.IN_PROGRESS);
            examRepository.update(updateIng,
                    new LambdaUpdateWrapper<Exam>()
                            .in(Exam::getId, inProcessExamIds)
            );
        }
        if(!terminateExamIds.isEmpty()){

            Exam updateTerminate = new Exam();
            updateTerminate.setStatus(ExamStatusEnum.TERMINATE);
            examRepository.update(updateTerminate,
                    new LambdaUpdateWrapper<Exam>()
                            .in(Exam::getId, terminateExamIds)
            );
            LambdaQueryWrapper<ExamRecords> lqwRecords = new LambdaQueryWrapper<>();
            lqwRecords.in(ExamRecords::getExamId, terminateExamIds);
            lqwRecords.eq(ExamRecords::getStatus,ExamRecordsStatusEnum.IN_PROGRESS.getCode()); //进行中的考试记录
            List<ExamRecords> records = examRecordsService.list(lqwRecords);
                records.forEach(record -> {
                    record.setStatus(ExamRecordsStatusEnum.UNDER_REVIEW);
                    record.setSubmitTime(LocalDateTime.now());
                });
                examRecordsService.updateBatchById(records);

                rabbitTemplate.convertAndSend(RabbitMqConstant.AUTO_READ_OVER_EXAM_EXCHANGE,"",records);

        }

        //移除ZSet中符合removeIds的member
        if (!removeIds.isEmpty()) {
            redisTemplate.opsForZSet().remove(RedisConstant.UN_START_EXAM_ZSET_KEY, removeIds.toArray());
        }
    }

}
