package com.pwy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.entity.pojo.ExamAnswers;
import com.pwy.entity.pojo.ExamQue;
import com.pwy.entity.pojo.QueBase;
import com.pwy.enums.QuestionTypeEnum;
import com.pwy.service.ExamAnswersService;
import com.pwy.service.ExamQueService;
import com.pwy.repository.ExamQueMapper;
import com.pwy.service.QueBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExamQueServiceImpl extends ServiceImpl<ExamQueMapper, ExamQue>
implements ExamQueService{
    @Autowired
    private QueBaseService queBaseService;

    @Autowired
    private ExamAnswersService examAnswersService;
    @Transactional
    //自动批阅选择题，判断题部分
    @Override
    public void autoReadOver(String examId,String recordId){
        LambdaQueryWrapper<ExamQue> lqwEQ=new LambdaQueryWrapper<>();
        lqwEQ.eq(ExamQue::getExamId,examId);
        List<String> examQuesIds = this.list(lqwEQ).stream().map(ExamQue::getQueId).toList(); //该考试下的所有题目ids
        LambdaQueryWrapper<QueBase> lqwQB=new LambdaQueryWrapper<>();
        lqwQB.in(QueBase::getId,examQuesIds);
        lqwQB.in(QueBase::getQuestionType, QuestionTypeEnum.SINGLE_CHOICE,QuestionTypeEnum.MULTIPLE_CHOICE,QuestionTypeEnum.JUDGE);
        List<QueBase> ques = queBaseService.list(lqwQB); //该考试下所有的选择题，判断题
        if(ques.isEmpty()) return; //说明这个考试没有选择、判断题
        //按照题目id进行分组
        Map<String,QueBase> queGroup=new HashMap<>();
        //收集题目的id
        List<String> queIds = ques.stream().map(QueBase::getId).toList();
        for (QueBase que : ques) {
            queGroup.put(que.getId(),que);
        }
        LambdaQueryWrapper<ExamAnswers> lqwEA=new LambdaQueryWrapper<>();
        lqwEA.eq(ExamAnswers::getExamId,examId);
        lqwEA.eq(ExamAnswers::getRecordId,recordId);
        lqwEA.in(ExamAnswers::getQueId,queIds);
        List<ExamAnswers> queAnswers = examAnswersService.list(lqwEA); //这些题目用户的回复
        if(queAnswers.isEmpty()) return; //说明用户可能没答题
        List<ExamAnswers> updateList=new ArrayList<>(); //需要更新的队列
        for (ExamAnswers speak : queAnswers) {
            String queId = speak.getQueId();
            QueBase queBase = queGroup.get(queId);//该题目的信息
            BigDecimal score = queBase.getScore();//该题目的分值
            String answer = queBase.getAnswer(); //该题目的标准答案
            QuestionTypeEnum questionType = queBase.getQuestionType(); //该题目的类型
            String response = speak.getAnswer(); //用户的回答
            if(questionType.equals(QuestionTypeEnum.SINGLE_CHOICE)||questionType.equals(QuestionTypeEnum.JUDGE)){
                //如果题目类型为单选和判断，只需判断值是否相同即可
                if(response.equals(answer)){
                    speak.setScore(score);
                    updateList.add(speak);
                }

            }else {
                //多选
                String answerOrder = Arrays.stream(answer.split(",")).sorted().collect(Collectors.joining()); //排序好的标准答案字符串
                String responseOrder = Arrays.stream(response.split(",")).sorted().collect(Collectors.joining());//排序好的用户回答字符串
                if(responseOrder.equals(answerOrder)){
                    speak.setScore(score);
                    updateList.add(speak);
                }
            }
        }
        if(!updateList.isEmpty()){
            examAnswersService.updateBatchById(updateList);
        }
    }
}
