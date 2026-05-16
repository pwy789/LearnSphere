package com.pwy.controller;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.authorization.LearnSphereAuthorize;
import com.pwy.common.Result;
import com.pwy.entity.SystemRole;
import com.pwy.entity.dto.StudentDetailDto;
import com.pwy.entity.pojo.MyCourse;
import com.pwy.service.MyCourseService;
import com.pwy.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;



@Slf4j
@RestController
@RequestMapping("/myCourse")
@RequiredArgsConstructor
public class MyCourseController {

    private final MyCourseService myCourseService;


    //返回课程的状态(根据该课程对于用户返回课程详情页面中按钮的点击事件)
    @PostMapping("/status/{courseId}")
    public Result returnCourseStatusForUser(@PathVariable String courseId){
        return myCourseService.returnCourseStatusForUser(courseId);
    }
    @LearnSphereAuthorize(authorities = "course:toWarehouse")
    //将免费课程添加至库中
    @PostMapping("/add/{courseId}")
    public Result addFreeCourseToWarehouse(@PathVariable String courseId){
       return myCourseService.addFreeCourseToWarehouse(courseId);
   }
    @LearnSphereAuthorize(authorities = "myCourse:list")
    //获取我的课程
    @GetMapping
    public Result getMyCourse(@RequestParam("page") Integer page,@RequestParam("pageSize") Integer pageSize,@RequestParam("search") String search){
       if(page<=0) return Result.error("请给出正确的页码");
       if(pageSize<=0) return Result.error("请给出正确的页容量");
       return myCourseService.getMyCourse(page,pageSize,search);
    }
    //获取我的课程详情信息
    @GetMapping("/detail/{courseId}")
    public Result getMyCourseDetail(@PathVariable String courseId){
        return myCourseService.getMyCourseDetail(courseId);
    }
    //保存当前的学习进度
    @PostMapping("/saveProgress")
    public Result saveProgress(@RequestBody MyCourse myCourse){
        String token = myCourse.getStudentId(); //这个是前端传来的token,不是学生id,由于该接口网关放行了,因此这里需要做登录校验
        if (!JwtUtils.verify(token)) {
            return Result.error("请先登录！");
        }
        SystemRole sr = JwtUtils.getUserInfo(token);
        String studentId = sr.getId();
        if(studentId==null) return Result.error("请先登录!");
        myCourse.setStudentId(studentId);
        return myCourseService.saveProgress(myCourse);
    }
    //获取课程的观看进度
    @GetMapping("/progress/{courseId}")
    public Result getProgress(@PathVariable("courseId") String courseId){
        return myCourseService.getProgress(courseId);
    }
    //学生详情页下获取学生的课程
    @PostMapping("/detailList")
    public Result getStudentCourses(@RequestBody StudentDetailDto dto){
        Integer page = dto.getPage();
        if(page<1) return Result.error("请给出合理的页码！");
        Integer pageSize = dto.getPageSize();
        if(pageSize<=0) return Result.error("请给出合理的页大小！");
        String userId = dto.getUserId();
        if(StringUtils.isBlank(userId)) return Result.error("未知用户！");
        return myCourseService.getStudentCourses(dto);
    }

}
