package com.pwy.clients;


import com.pwy.entity.CourseDetail;
import com.pwy.entity.CourseFeignVo;
import com.pwy.entity.CourseForTeacherPublish;
import com.pwy.entity.StudyProgress;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.xml.transform.Result;
import java.util.List;
import java.util.Map;


@FeignClient(value = "CourseService",path = "/feign")
public interface CourseClient {
    //根据课程id获取课程的基本信息
    @GetMapping("/getById/{courseId}")
    CourseFeignVo getById(@PathVariable String courseId);

    //批量获取课程信息
    @GetMapping("/batchGetById")
    List<CourseFeignVo> batchGetById(@RequestParam("ids") List<String> ids);

   //根据课程id获取课程的详情数据(包括课程的基本信息,课程大纲信息,课程的购买人数,授课教师,第一节视频url)
    @GetMapping("/detail/{courseId}")
     CourseDetail getCourseDetail(@PathVariable String courseId);

    //根据id分别获取课程主分类名称和课程子分类名称
    @GetMapping("/getCategoryNameById")
    Map<String,String> getCourseCategoryName(@RequestParam("mainId") Integer mainId,@RequestParam("subId") Integer subId);

    //根据节id获取视频id
    @GetMapping("/getVideoIdBySectionId")
    String getVideoIdBySectionId(@RequestParam("sectionId") String sectionId);
    //根据节id获取课程id
    @GetMapping("/getCourseIdBySectionId")
     String getCourseIdBySectionId(@RequestParam("sectionId") String sectionId);
    //根据节id判断教师是否拥有对于某视频url的获取权
    @GetMapping("/VideoRightForTeacher")
    String VideoRightForTeacher(@RequestParam("sectionId") String sectionId,@RequestParam("userId") String userId);

    //这个feign用来同步数据
    @GetMapping("/detail/synchronize")
    List<CourseDetail> synchronizeData(@RequestParam("page") Integer page);

    //修改参与人数
    @PutMapping("/joinNumber/change/{courseId}")
    void joinNumberChange(@PathVariable("courseId")String courseId,@RequestParam("count") Integer count);

    //根据课程名称模糊匹配课程,返回课程id
    @GetMapping("/getByName")
    List<CourseFeignVo> getByName(@RequestParam("search") String search);

    //Learn服务调用,获取课程的观看进度
    @GetMapping("/progress")
    StudyProgress getStudyProgress(@RequestParam("courseId") String courseId,@RequestParam("curChapterId") String curChapterId,@RequestParam("curSectionId") String curSectionId);

    //查询某个教师所发布的课程
    @GetMapping("/teacherPublish/{teacherId}")
    List<CourseForTeacherPublish> getTeacherPublishCourse(@PathVariable String teacherId);

    //批量查询某个学生所购买的课程信息
    @GetMapping("/studentDetail/listByIds")
    List<CourseForTeacherPublish> getStudentBuyCourses(@RequestParam("ids") List<String> ids);

    //根据子分类id查询出其下的课程集合
    @GetMapping("/getCourseListBySubId")
    List<CourseFeignVo> getCourseListBySubId(@RequestParam("subcategoryId")String subcategoryId);

    @PostMapping("/localMessage/callback/coursePublish")
    void coursePublishCallback(@RequestBody Map<String,Object> result);
}
