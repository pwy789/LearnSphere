package com.pwy.feign;


import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pwy.clients.UserClient;
import com.pwy.entity.*;
import com.pwy.entity.pojo.Course;
import com.pwy.entity.pojo.CourseChapter;
import com.pwy.entity.pojo.CourseSection;
import com.pwy.enums.CourseStatusEnum;
import com.pwy.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RequestMapping("/feign")
@RestController
public class CourseFeign {

    @Autowired
    private CourseService courseService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private SubCategoryService subCategoryService;

    @Autowired
    private CourseChapterService courseChapterService;

    @Autowired
    private CourseSectionService courseSectionService;


    @Autowired
    private UserClient userClient;

    @GetMapping("/getById/{courseId}")
    public CourseFeignVo getById(@PathVariable String courseId){
        Course course = courseService.getById(courseId);
        if(course==null) return null;
        return BeanUtil.copyProperties(course, CourseFeignVo.class);
    }
    @GetMapping("/batchGetById")
    public List<CourseFeignVo> batchGetById(@RequestParam("ids") List<String> ids){
        List<Course> courseList = courseService.listByIds(ids);
        if(courseList==null||courseList.isEmpty()) return null;
        return BeanUtil.copyToList(courseList,CourseFeignVo.class);
    }

    @GetMapping("/detail/{courseId}")
     public CourseDetail getCourseDetail(@PathVariable String courseId){
        Course course = courseService.getById(courseId); //课程基本信息
        if(course==null) return null;
        String formatStartTime = course.getStartTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        course.setStartTime(LocalDateTime.parse(formatStartTime));
        String formatCreateTimme = course.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        course.setCreateTime(LocalDateTime.parse(formatCreateTimme));
        String formatUpdateTime = course.getUpdateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        course.setUpdateTime(LocalDateTime.parse(formatUpdateTime));
        return beanToCourseDetail(course);
    }
    //根据节id获取视频id
    @GetMapping("/getVideoIdBySectionId")
    public String getVideoIdBySectionId(@RequestParam("sectionId") String sectionId){
        return courseSectionService.getById(sectionId).getVideoId();
    }
   //根据节id判断教师是否拥有对于某视频url的获取权
   @GetMapping("/VideoRightForTeacher")
   public String VideoRightForTeacher(@RequestParam("sectionId") String sectionId,@RequestParam("userId") String userId){
       CourseSection courseSection = courseSectionService.getById(sectionId);
       String chapterId = courseSection.getChapterId();
       String courseId = courseChapterService.getById(chapterId).getCourseId();
       Course course = courseService.getById(courseId);
       Integer teacherId = course.getTeacherId();
       if(teacherId.toString().equals(userId)){
           //说明该老师可以获取视频
           return courseSection.getVideoId();
       }
       //没有权限获取
       return null;
   }
    //根据节id获取课程id
    @GetMapping("/getCourseIdBySectionId")
    public String getCourseIdBySectionId(@RequestParam("sectionId") String sectionId){
        CourseSection courseSection = courseSectionService.getById(sectionId);
        String chapterId =  courseSection.getChapterId();
        return courseChapterService.getById(chapterId).getCourseId();
    }
    //根据id分别获取课程主分类名称和课程子分类名称
    @GetMapping("/getCategoryNameById")
    public Map<String,String> getCourseCategoryName(@RequestParam("mainId") Integer mainId,@RequestParam("subId") Integer subId){
        String mainCategoryName = categoryService.getById(mainId).getName();
        String subCategoryName = subCategoryService.getById(subId).getName();
        Map<String,String> categoryMap=new HashMap<>();
        categoryMap.put("mainCategoryName",mainCategoryName);
        categoryMap.put("subCategoryName",subCategoryName);
        return categoryMap;
    }

    @GetMapping("/detail/synchronize")
    List<CourseDetail> synchronizeData(@RequestParam("page")Integer page){
        Page<Course> p=new Page<>(page,20);
        LambdaQueryWrapper<Course> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Course::getStatus, CourseStatusEnum.COURSE_PUBLISHED.getCode());
        List<Course> courses = courseService.list(p,lqw);
        if(courses.isEmpty()) return Collections.emptyList();
        List<CourseDetail> result=new ArrayList<>();
        for (Course course : courses) {
            CourseDetail courseDetail = beanToCourseDetail(course);
            result.add(courseDetail);
        }
        return result;
    }
    //修改参与人数
    @PutMapping("/joinNumber/change/{courseId}")
    public void joinNumberChange(@PathVariable("courseId") String courseId,@RequestParam("count") Integer count){
        UpdateWrapper<Course> updateWrapper=new UpdateWrapper<>();
        updateWrapper.setSql("join_number=IFNULL(join_number,0)+"+count);
        updateWrapper.eq("id",courseId);
        boolean isUpdateSuccess = courseService.update(updateWrapper);
        if(!isUpdateSuccess) throw new RuntimeException("修改参与人数失败!");
    }

    private CourseDetail beanToCourseDetail(Course course) {
        CourseDetail courseDetail = BeanUtil.copyProperties(course, CourseDetail.class);
        Integer subCategoryId = course.getSubCategoryId(); //子分类id,根据这个id拿到主分类id
        Integer mainCategoryId = subCategoryService.getById(subCategoryId).getCategoryId(); //主分类id
        courseDetail.setMainCategoryId(mainCategoryId);
        Integer teacherId = course.getTeacherId();
        TeacherVo teacherVo = userClient.getTeacherById(teacherId);
        courseDetail.setTeacherInfo(teacherVo);
        String courseId = course.getId();
        List<OutlinesTitleVo> otv = courseService.getOutlinesTitleVos(courseId);
        courseDetail.setOutlines(otv);
        return courseDetail;
    }

    //根据课程名称模糊匹配课程,返回课程id
    @GetMapping("/getByName")
    public List<CourseFeignVo> getByName(@RequestParam("search") String search){
        LambdaQueryWrapper<Course> lqw=new LambdaQueryWrapper<>();
        lqw.like(Course::getName,search);
        List<Course> courses = courseService.list(lqw);
        if(courses==null) return null;
        return BeanUtil.copyToList(courses, CourseFeignVo.class);
    }
    //Learn服务调用,获取课程的观看进度
    @GetMapping("/progress")
    public StudyProgress getCourseProgress(@RequestParam("courseId") String courseId,@RequestParam(value = "curChapterId",required = false) String curChapterId,@RequestParam(value = "curSectionId",required = false) String curSectionId){

        LambdaQueryWrapper<CourseChapter> chapterLqw=new LambdaQueryWrapper<>();
        chapterLqw.eq(CourseChapter::getCourseId,courseId);
        chapterLqw.orderByAsc(CourseChapter::getSort);
        List<CourseChapter> chapterList = courseChapterService.list(chapterLqw);
        String curChapterTitle = null; //当前观看的章标题
        String curSectionTitle=null;
        int sectionTotal=0; //总节数
        int curViewSection = 0; //记录当前观看到的节数
        for (CourseChapter courseChapter : chapterList) {
            String chapterId = courseChapter.getId();
            if(curChapterTitle==null&&chapterId.equals(curChapterId)){
                curChapterTitle = courseChapter.getTitle();
            }
            LambdaQueryWrapper<CourseSection> sectionLqw=new LambdaQueryWrapper<>();
            sectionLqw.orderByAsc(CourseSection::getSort);
            sectionLqw.eq(CourseSection::getChapterId,chapterId);
            List<CourseSection> sectionList = courseSectionService.list(sectionLqw);
            sectionTotal+=sectionList.size();
            if(curChapterId==null ||curSectionId==null) continue;

            if(curSectionTitle==null){
                for (CourseSection courseSection : sectionList) {
                    curViewSection+=1;
                    String sectionId = courseSection.getId();
                    if(sectionId.equals(curSectionId)){
                        curSectionTitle=courseSection.getTitle();
                        break;
                    }

                }
            }

        }
        StudyProgress studyProgress=new StudyProgress();
        if(curChapterId==null ||curSectionId==null){
            studyProgress.setCurViewSection(0);
            studyProgress.setSectionTotal(sectionTotal);
        }else {
            studyProgress.setCurChapterTitle(curChapterTitle);
            studyProgress.setCurSectionTitle(curSectionTitle);
            studyProgress.setSectionTotal(sectionTotal);
            studyProgress.setCurViewSection(curViewSection);
        }
        return studyProgress;
    }
    //查询某个教师所发布的课程
    @GetMapping("/teacherPublish/{teacherId}")
    public List<CourseForTeacherPublish> getTeacherPublishCourse(@PathVariable String teacherId){
        LambdaQueryWrapper<Course> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Course::getTeacherId,teacherId);
        lqw.eq(Course::getStatus,CourseStatusEnum.COURSE_PUBLISHED.getCode());
        List<Course> courseList = courseService.list(lqw);
        if(courseList==null||courseList.isEmpty()) return null;
        return BeanUtil.copyToList(courseList,CourseForTeacherPublish.class);
    }
    //批量查询某个学生所购买的课程信息
    @GetMapping("/studentDetail/listByIds")
    public List<CourseForTeacherPublish> getStudentBuyCourses(@RequestParam("ids") List<String> ids){
        LambdaQueryWrapper<Course> lqw=new LambdaQueryWrapper<>();
        lqw.in(Course::getId,ids);
        List<Course> courses = courseService.list(lqw);
        return BeanUtil.copyToList(courses,CourseForTeacherPublish.class);
    }
    @GetMapping("/getCourseListBySubId")
    //根据子分类id查询出其下的课程集合
    public List<CourseFeignVo> getCourseListBySubId(String subcategoryId){
        LambdaQueryWrapper<Course> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Course::getSubCategoryId,subcategoryId);
        List<Course> courses = courseService.list(lqw);
        return BeanUtil.copyToList(courses,CourseFeignVo.class);
    }
}
