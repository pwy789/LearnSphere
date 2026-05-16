package com.pwy.listener;

import com.pwy.constants.RabbitMqConstant;
import com.pwy.entity.pojo.ExamRecords;
import com.pwy.service.ExamQueService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

//监听考试相关消息
@Component
@Slf4j
public class ExamListener {

    @Autowired
    private ExamQueService examQueService;

    @RabbitListener(queues = RabbitMqConstant.AUTO_READ_OVER_EXAM_QUEUE)
    public void autoReadOverExam(List<ExamRecords> records){
        for (ExamRecords record : records) {
            String examId = record.getExamId(); //考试id
            String recordId = record.getId(); //考试记录id
            log.info("考试记录：{} 正在自动批阅中...",recordId);
            examQueService.autoReadOver(examId,recordId);
        }

    }
}
