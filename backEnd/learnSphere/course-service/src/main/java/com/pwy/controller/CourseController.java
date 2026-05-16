package com.pwy.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.authorization.LearnSphereAuthorize;
import com.pwy.common.Result;
import com.pwy.entity.dto.*;
import com.pwy.service.CourseService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
public class CourseController {
    @Resource
    private CourseService courseService;

    @LearnSphereAuthorize(authorities = "course:saveToDraft")
    //将课程信息保存至草稿
    @PostMapping("/save")
    public Result saveCourseToDraft(@RequestBody CourseSave courseSave) {
        return courseService.saveCourseToDraft(courseSave);
    }
    @LearnSphereAuthorize(authorities = "course:draft:list")
    // 分页获取草稿基本数据
    @PostMapping("/draft/search")
    public Result SearchDraftList(@RequestBody DraftSearchCondition condition) {
        return courseService.SearchDraftList(condition);
    }
    //获取课程的大纲信息
    @GetMapping("/outline")
    public Result getOutline(@RequestParam("id") String id) {
        return courseService.getOutline(id);
    }
    @LearnSphereAuthorize(authorities = "course:draft:update")
    //修改草稿
    @PutMapping("/update")
    public Result updateDraft(@RequestBody DraftUpdate draftUpdate) {
        return courseService.updateDraft(draftUpdate);
    }
    @LearnSphereAuthorize(authorities = "course:draft:del")
    //删除草稿
    @DeleteMapping("/{id}")
    public Result delDraft(@PathVariable String id) {
        return courseService.delDraft(id);
    }

    //按条件查询课程(教师端)
    @PostMapping("/teacherSearch")
    public Result searchCourseByCondition(@RequestBody CourseSearch condition) {

        return courseService.searchCourseByCondition(condition);
    }

    @PostMapping("/admin/search")
    //按条件查询课程(管理员端)
    public Result searchCourseForAdmin(@RequestBody SearchCondition searchCondition) {
        return courseService.searchCourseForAdmin(searchCondition);
    }
    @LearnSphereAuthorize(authorities = "course:toDraft")
    //修改课程状态为草稿
    @PutMapping("/toDraft/{id}")
    public Result updateCourseToDraft(@PathVariable String id) {
        return courseService.updateCourseToDraft(id);
    }
    @LearnSphereAuthorize(authorities = "course:submitReview")
    //修改课程状态为审核中
    @PutMapping("/toUnderReview/{id}")
    public Result updateDraftToUnderReview(@PathVariable String id) {
        return courseService.updateDraftToUnderReview(id);
    }

    //  根据id查询课程
    @GetMapping("/getById/{id}")
    public Result getCourseById(@PathVariable String id) {
        return courseService.getCourseById(id);
    }
    @LearnSphereAuthorize(authorities = "course:review:unpass")
    // 课程审核不通过
    @PutMapping("/reject/{id}")
    public Result unPassed(@PathVariable String id, @RequestParam("reason") String reason) {
        return courseService.unPassed(id, reason);
    }
    @LearnSphereAuthorize(authorities = "course:review:pass")
    // 课程审核通过
    @PutMapping("/pass/{id}")
    public Result pass(@PathVariable String id) {
        return courseService.pass(id);
    }
    @LearnSphereAuthorize(authorities = "course:publish")
    // 发布课程
    @PutMapping("/publish/{id}")
    public Result publishCourse(@PathVariable String id) {
        return courseService.publishCourse(id);
    }
    @LearnSphereAuthorize(authorities = "course:stopSale")
    // 下架课程
    @PutMapping("/stopSale/{id}")
    public Result stopSale(@PathVariable String id) {
        return courseService.stopSale(id);
    }

    //查看课程详情信息
    @GetMapping("/detail/{courseId}")
    public Result getCourseDetail(@PathVariable String courseId) {
        if (!courseId.matches("^[1-9]\\d*$")) return Result.error("请给定合理的课程id!");
        return courseService.getCourseDetail(courseId);
    }

    //获取精选课程数据
    @GetMapping("/fine")
    public Result getFineCourse(){
        return courseService.getFineCourse();
    }

    //获取教师的所有已发布课程
    @GetMapping("/publishedList")
    public Result getPublishedCourse(){
        return  courseService.getPublishedCourse();
    }

    //按课程名称进行模糊查找
    @GetMapping("/likeQuery")
    public Result getCourseByLikeQuery(@RequestParam("name") String name){
        if(StringUtils.isBlank(name.trim())) return Result.success();
        return courseService.getCourseByLikeQuery(name);
    }
    //根据课程子id查询出对应的课程集合
    @GetMapping("/getCourseListBySubId")
    public Result getCourseListBySubId(@RequestParam(value = "subId",required = false) String subId){
        return courseService.getCourseListBySubId(subId);
    }
}
