package com.pwy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.common.PaginationRequest;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.entity.SortRule;
import com.pwy.entity.dto.AddQuestion;
import com.pwy.entity.dto.QueryQuestions;
import com.pwy.entity.other.ChoiceOptions;
import com.pwy.entity.pojo.QueBase;
import com.pwy.entity.pojo.QueOptions;
import com.pwy.enums.QuestionTypeEnum;
import com.pwy.repository.QueBaseRepository;
import com.pwy.service.QueBaseService;
import com.pwy.service.QueOptionsService;
import com.pwy.utils.SecurityContext;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class QueBaseServiceImpl extends ServiceImpl<QueBaseRepository, QueBase> implements QueBaseService {
    @Resource
    private QueOptionsService queOptionsService;
    @Transactional
    @Override
    public Result addQuestion(AddQuestion addQuestion) {
        QueBase queBase = BeanUtil.copyProperties(addQuestion, QueBase.class);
        queBase.setId(UUID.randomUUID().toString(true)); //设置id
        queBase.setTeacherId(Integer.valueOf(SecurityContext.getUser().getId()));
        save(queBase);
        QuestionTypeEnum questionType = queBase.getQuestionType();
        if(questionType.equals(QuestionTypeEnum.SINGLE_CHOICE)||questionType.equals(QuestionTypeEnum.MULTIPLE_CHOICE)){
            //题目类型为单/多选题,需要存储选项到题目——选项表
            List<QueOptions> options=new ArrayList<>();
            for (int i=0; i< addQuestion.getChoiceOptions().size();i++) {
                QueOptions queOptions=new QueOptions();
                queOptions.setId(UUID.randomUUID().toString());
                queOptions.setQueId(queBase.getId());
                queOptions.setContent(addQuestion.getChoiceOptions().get(i).getContent());
                queOptions.setIsCorrect(addQuestion.getChoiceOptions().get(i).getIsCorrect());
                queOptions.setSortOrder(i+1);
                options.add(queOptions);
            }
            queOptionsService.saveBatch(options);
        }
        return Result.success("题目添加成功！");
    }

    @Override
    public Result queryQuestions(PaginationRequest<QueryQuestions> request) {
        QueryQuestions condition = request.getCondition();
        Page<QueBase> p=new Page<>(request.getPage(),request.getPageSize());

        LambdaQueryWrapper<QueBase> lqw=new LambdaQueryWrapper<>();
        String courseId = condition.getCourseId();
        lqw.eq(StringUtils.isNotBlank(courseId),QueBase::getCourseId,courseId);
        lqw.eq(QueBase::getTeacherId,Integer.valueOf(SecurityContext.getUser().getId()));
        String questionType = condition.getQuestionType();
        if(QuestionTypeEnum.isLegal(questionType)){
            lqw.eq(QueBase::getQuestionType,questionType);
        }
        String questionContent = condition.getQuestionContent();
        lqw.like(StringUtils.isNotBlank(questionContent),QueBase::getContent,questionContent);
        SortRule sortRule = condition.getSortRule();
        if(sortRule!=null) {
            String field = sortRule.getField();
            String sort = sortRule.getSort();
            lqw.orderBy(true,sort.equals("asc"),field.equals("createTime")?QueBase::getCreateTime:QueBase::getUpdateTime);
        }

        Page<QueBase> page = this.page(p, lqw);
        long total = page.getTotal();
        PaginationResult<QueBase> result=new PaginationResult<>(Collections.emptyList(),0L);
        List<QueBase> records = page.getRecords();
        if(records==null||records.isEmpty()) return Result.success(result);
        result.setTotal(total);
        result.setData(records);

        return Result.success(result);
    }
    @Transactional
    @Override
    public Result batchDel(List<String> ids) {
        this.removeByIds(ids);
        LambdaQueryWrapper<QueOptions> lqw=new LambdaQueryWrapper<>();
        lqw.in(QueOptions::getQueId,ids);
        queOptionsService.remove(lqw);
        return Result.success("删除成功！");
    }

    @Override
    public Result getQuestionById(String id) {
        QueBase queBase = getById(id);
        if(queBase==null) return Result.error("题目不存在！");
        AddQuestion addQuestion = BeanUtil.copyProperties(queBase, AddQuestion.class);
        QuestionTypeEnum questionType = queBase.getQuestionType();
        if(questionType.equals(QuestionTypeEnum.SINGLE_CHOICE)||questionType.equals(QuestionTypeEnum.MULTIPLE_CHOICE)){
            //获取其选项
            LambdaQueryWrapper<QueOptions> lqw=new LambdaQueryWrapper<>();
            lqw.eq(QueOptions::getQueId,id);
            List<QueOptions> options = queOptionsService.list(lqw);
            List<ChoiceOptions> choices = options.stream().map(s -> {
                ChoiceOptions choiceOption = new ChoiceOptions();
                choiceOption.setContent(s.getContent());
                choiceOption.setIsCorrect(s.getIsCorrect());
                choiceOption.setId(s.getId());
                return choiceOption;
            }).toList();
            addQuestion.setChoiceOptions(choices);
        }
        return Result.success(addQuestion);
    }

    @Transactional
    @Override
    public Result updateQuestion(AddQuestion addQuestion) {
        //更新基本信息部分
        QueBase queBase = BeanUtil.copyProperties(addQuestion, QueBase.class);
        String queId = queBase.getId();
        QueBase storeQue = getById(queId);
        if(storeQue==null) return Result.error("题目不存在！");
        updateById(queBase); //更新基本数据类型
        QuestionTypeEnum questionType = addQuestion.getQuestionType();
        QuestionTypeEnum storeQueQuestionType = storeQue.getQuestionType();
        if(QuestionTypeEnum.isChoice(storeQueQuestionType.getValue())&&!QuestionTypeEnum.isChoice(questionType.getValue())){
            //之前是选择题，现在不是了，需要删除选项表
            LambdaQueryWrapper<QueOptions> lqw=new LambdaQueryWrapper<>();
            lqw.eq(QueOptions::getQueId,queId);
            queOptionsService.remove(lqw);
        }else if(questionType.equals(storeQueQuestionType)&&QuestionTypeEnum.isChoice(questionType.getValue())){
            //题型没有变化,还是选择题,进行修改操作
            List<ChoiceOptions> choiceOptions = addQuestion.getChoiceOptions();
            for (ChoiceOptions choiceOption : choiceOptions) {
                QueOptions queOptions = BeanUtil.copyProperties(choiceOption, QueOptions.class);
                queOptionsService.updateById(queOptions);
            }
        }else if(!QuestionTypeEnum.isChoice(storeQueQuestionType.getValue())&&QuestionTypeEnum.isChoice(questionType.getValue())){
            //之前不是选择题，现在是选择题了，需要插入数据
            List<QueOptions> options=new ArrayList<>();
            for (int i=0; i< addQuestion.getChoiceOptions().size();i++) {
                QueOptions queOptions=new QueOptions();
                queOptions.setId(UUID.randomUUID().toString());
                queOptions.setQueId(queId);
                queOptions.setContent(addQuestion.getChoiceOptions().get(i).getContent());
                queOptions.setIsCorrect(addQuestion.getChoiceOptions().get(i).getIsCorrect());
                queOptions.setSortOrder(i+1);
                options.add(queOptions);
            }
            queOptionsService.saveBatch(options);
        }
        return Result.success("修改成功！");
    }

    @Override
    public Result listById(String courseId) {
        LambdaQueryWrapper<QueBase> lqw=new LambdaQueryWrapper<>();
        lqw.eq(QueBase::getCourseId,courseId);
        List<QueBase> list = this.list(lqw);
        return Result.success(list);
    }

}
