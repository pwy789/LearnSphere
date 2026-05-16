package com.pwy.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.common.Result;
import com.pwy.entity.dto.CreateRemark;
import com.pwy.entity.dto.GetReplyParams;
import com.pwy.entity.dto.RootRemarkQuery;
import com.pwy.entity.pojo.Course;
import com.pwy.entity.pojo.CourseRemark;
import com.pwy.service.CourseRemarkService;
import com.pwy.service.CourseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RequestMapping("/remark")
@RestController
@Slf4j
public class CourseRemarkController {

    @Autowired
    private CourseService courseService;
    @Autowired
    private CourseRemarkService courseRemarkService;
    //发表一条评论
    @PostMapping("/send")
    public Result createARemark(@RequestBody CreateRemark params){
        String content = params.getContent();
        if(StringUtils.isBlank(content)) return Result.error("请输入评论内容！");
        BigDecimal star = params.getStar();
        if(star==null||star.longValue()<0||star.longValue()>5) return Result.error("请给出正确的星级！");
        String courseId = params.getCourseId();
        if(courseId==null||courseId.equals("")) return Result.error("请选择要评论的课程！");
        if (courseService.getById(courseId)==null) {
            return Result.error("课程不存在！");
        }
        return courseRemarkService.createARemark(params);
    }
    //根据课程id查询根评论
    @PostMapping("/list")
    public Result getCourseRootRemark(@RequestBody RootRemarkQuery params){
        Integer page = params.getPage();
        if(page<1) return Result.error("请给出合理的页码！");
        Integer pageSize = params.getPageSize();
        if(pageSize<=0) return Result.error("请给出合理的页大小！");
        return courseRemarkService.getCourseRootRemark(params);
    }
   //获取根评论下子级回复
   @PostMapping("/replyList")
   public Result getReplyList(@RequestBody GetReplyParams params){
       String courseId = params.getCourseId();
       Course course = courseService.getById(courseId);
       if(course==null) return Result.error("课程不存在！");
       String commentId = params.getCommentId();
       CourseRemark comment = courseRemarkService.getById(commentId);
       if(comment==null) return Result.error("根评论不存在！");
       String rootCommentId = comment.getRootCommentId();
       if(!rootCommentId.equals("0")) return Result.error("该评论不是根评论！");
       Integer size = params.getSize(); //允许最大一次获取10条回复
       if(size<=0||size>10) return Result.error("请给出合理的回复请求大小！");
       Integer index = params.getIndex();
       if(index==null) return Result.error("回复列表起始索引不能为空！");
       return courseRemarkService.getReplyList(params);
   }
    //计算课程的星级
    @GetMapping("/star/{courseId}")
    public Result getCourseStar(@PathVariable String courseId){
        if(!courseId.matches("^[1-9]\\d*$")) return Result.error("请给定合理的课程id!");
        return courseRemarkService.getCourseStar(courseId);
    }
}
