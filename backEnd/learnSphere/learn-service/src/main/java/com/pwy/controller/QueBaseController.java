package com.pwy.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.authorization.LearnSphereAuthorize;
import com.pwy.clients.CourseClient;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.CourseFeignVo;
import com.pwy.entity.SortRule;
import com.pwy.entity.dto.AddQuestion;
import com.pwy.entity.dto.QueryQuestions;
import com.pwy.enums.QuestionTypeEnum;
import com.pwy.service.QueBaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
@Slf4j
@RestController
@RequestMapping("/question")
public class QueBaseController {

    @Autowired
    private CourseClient courseClient;

    @Autowired
    private QueBaseService queBaseService;
    //添加一个题目
    @LearnSphereAuthorize(authorities = "exam:question:add")
    @PostMapping("/addQuestion")
    public Result addQuestion(@RequestBody AddQuestion addQuestion){
        Result error = questionBaseCheck(addQuestion);
        if (error != null) return error;
        return queBaseService.addQuestion(addQuestion);
    }
    //分页查询某个课程的题库(教师)
    @LearnSphereAuthorize(authorities = "exam:question:query")
    @PostMapping("/listById")
    public Result queryQuestions(@RequestBody PaginationRequest<QueryQuestions> request){
        request.check();
        SortRule sortRule = request.getCondition().getSortRule();
        if(sortRule!=null){ //检查排序方式是否合法
            sortRule.isSortLegal();
        }
        return queBaseService.queryQuestions(request);
    }
    //批量删除题目
    @LearnSphereAuthorize(authorities = "exam:question:batdel")
    @DeleteMapping("/batchDel")
    public Result batchDel(@RequestBody List<String> ids){

        return queBaseService.batchDel(ids);
    }
    //修改题目
    @PutMapping("/update")
    public Result updateQuestion(@RequestBody AddQuestion addQuestion){
        Result error = questionBaseCheck(addQuestion);
        if (error != null) return error;
        return queBaseService.updateQuestion(addQuestion);
    }

    private Result questionBaseCheck(AddQuestion addQuestion) {
        String title = addQuestion.getContent();
        if(StringUtils.isBlank(title)) return Result.error("题目名称不能为空！");
        String courseId = addQuestion.getCourseId();
        if(StringUtils.isBlank(courseId)) return Result.error("请选择课程！");
        CourseFeignVo isCourseExist = courseClient.getById(courseId);
        if(isCourseExist==null) return Result.error("所选课程不存在！");
        QuestionTypeEnum questionType = addQuestion.getQuestionType();

        if(questionType.equals(QuestionTypeEnum.SINGLE_CHOICE)||questionType.equals(QuestionTypeEnum.MULTIPLE_CHOICE)){
            //如果题目类型为选择题：判断选项是否为空
            if(addQuestion.getChoiceOptions()==null|| addQuestion.getChoiceOptions().isEmpty())
                return Result.error("请提供选项！");
        }
        BigDecimal score = addQuestion.getScore();
        String scoreString = score.toString();
        String scoreRegex = "^\\d{1,3}(\\.\\d)?$";
        if(!scoreString.matches(scoreRegex)) return Result.error("题目分值设置不合理！");
        String answer = addQuestion.getAnswer();
        if(StringUtils.isBlank(answer)) return Result.error("请给定答案！");
        return null;
    }

    //根据id获取题目详情
    @GetMapping("/getById/{id}")
    public Result getQuestionById(@PathVariable String id){
        return queBaseService.getQuestionById(id);
    }
    //获取某课程下的题库
    @GetMapping("/listByCourseId/{courseId}")
    public Result listById(@PathVariable String courseId){
        return queBaseService.listById(courseId);
    }
}
