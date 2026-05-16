package com.pwy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.clients.CourseClient;
import com.pwy.clients.UserClient;
import com.pwy.common.CustomException;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.CourseDetail;
import com.pwy.entity.CourseFeignVo;
import com.pwy.entity.CourseForTeacherPublish;
import com.pwy.entity.StudyProgress;
import com.pwy.entity.dto.StudentDetailDto;
import com.pwy.entity.pojo.MyCourse;
import com.pwy.entity.vo.MyCourseDetailVo;
import com.pwy.entity.vo.MyCourseStudyProgress;
import com.pwy.entity.vo.MyCourseVo;
import com.pwy.repository.MyCourseRepository;
import com.pwy.service.MyCourseService;
import com.pwy.utils.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;


@Slf4j
@RequiredArgsConstructor
@Service
public class MyCourseServiceImpl extends ServiceImpl<MyCourseRepository, MyCourse> implements MyCourseService {

    private final CourseClient courseClient;

    private final UserClient userClient;

    private final StringRedisTemplate redisTemplate;

    private final String RANDOM_IDENTITY= UUID.randomUUID().toString(true);

    private static final DefaultRedisScript<Long> ADD_TO_WAREHOUSE_UNLOCK_SCRIPT;

    static {
        ADD_TO_WAREHOUSE_UNLOCK_SCRIPT=new DefaultRedisScript<>();
        ADD_TO_WAREHOUSE_UNLOCK_SCRIPT.setLocation(new ClassPathResource("AddToWareHouseUnlock.lua"));
        ADD_TO_WAREHOUSE_UNLOCK_SCRIPT.setResultType(Long.class);
    }
    @Override
    public Result returnCourseStatusForUser(String courseId) {
        CourseFeignVo course = courseClient.getById(courseId);
        if(course==null){
            return Result.error("没有这个课程!");
        }
        LocalDateTime startTime = course.getStartTime();
        if(startTime.isAfter(LocalDateTime.now())){
            return Result.success("notStart","");
        }
        //课程开始了,看用户是否已经拥有该课程
        LambdaQueryWrapper<MyCourse> lqw=new LambdaQueryWrapper<>();
        String studentId = SecurityContext.getUser().getId();
        lqw.eq(MyCourse::getStudentId,studentId);
        lqw.eq(MyCourse::getCourseId,courseId);
        MyCourse myCourse = getOne(lqw);
        if(myCourse!=null){
            return Result.success("alreadyOwned","");
        }
        //用户没有该课程,接下来看课程价格是否免费
        BigDecimal price = course.getPrice();
        if(price==null){
            return Result.success("free","");
        }
        //用户既没有这个课程,这个课程也不是免费的,因此显示立即购买的样式
        return Result.success("buyNow","");
    }

    @Override
    public Result addFreeCourseToWarehouse(String courseId) {
        CourseFeignVo course = courseClient.getById(courseId);
         if(course==null){
             return Result.error("没有这个课程!");
         }
        BigDecimal price = course.getPrice();
         if(price!=null){
             return Result.error("该课程是收费课程,请先购买!");
         }
        LocalDateTime startTime = course.getStartTime();
         if(startTime.isAfter(LocalDateTime.now())){
             return Result.error("课程暂未开放!");
         }
        String studentId = SecurityContext.getUser().getId();
        String key = RedisConstant.COURSE_TO_WAREHOUSE_LOCK_PRE + studentId+":"+courseId;
        //一个线程去插入就行了
        try {
            if(Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, RANDOM_IDENTITY+Thread.currentThread().getId(),
                    RedisConstant.COURSE_TO_WAREHOUSE_LOCK_TTL, TimeUnit.SECONDS))){
                MyCourseService proxy = (MyCourseService) AopContext.currentProxy();
                proxy.insertToWareHouse(courseId);
            }else {
                return Result.error("请勿重复操作!");
            }
        }catch (Exception e){
            if(e instanceof DuplicateKeyException ){
                throw new CustomException("您已添加过了!");
            }
           throw new CustomException("服务器异常，请稍后重试!");
        }finally {
            addToWareHouseUnlock(key);
        }
        return Result.success("课程已成功入库!");

    }


    @Transactional(rollbackFor = Exception.class)
    public void insertToWareHouse(String courseId) {
        String studentId = SecurityContext.getUser().getId();
        //判断这个课程是否已经在库中了
        LambdaQueryWrapper<MyCourse> lqw=new LambdaQueryWrapper<>();
        lqw.eq(MyCourse::getCourseId,courseId);
        lqw.eq(MyCourse::getStudentId,studentId);
        MyCourse isExist = getOne(lqw);
        if(isExist!=null){
            throw new CustomException("您已添加过了!");
        }
        MyCourse myCourse=new MyCourse();
        myCourse.setCourseId(courseId);
        myCourse.setStudentId(studentId);
        myCourse.setStorageTime(LocalDateTime.now());
        save(myCourse);
        //远程调用课程服务,增加参与人数
        courseClient.joinNumberChange(courseId,1);
    }

    @Override
    public Result getMyCourse(Integer page, Integer pageSize, String search) {
        String studentId = SecurityContext.getUser().getId();
        LambdaQueryWrapper<MyCourse> lqw=new LambdaQueryWrapper<>();
        lqw.eq(MyCourse::getStudentId,studentId);
        if(StringUtils.isNotBlank(search)){
            List<CourseFeignVo> courses = courseClient.getByName(search);
            if(courses==null||courses.isEmpty()){
                //没有搜索到课程
                return Result.success(new PaginationResult<>(Collections.emptyList(), 0L));
            }
            List<String> courseIds = courses.stream().map(CourseFeignVo::getId).toList();
            lqw.in(MyCourse::getCourseId,courseIds);
            lqw.orderByAsc(MyCourse::getId);
        }
        IPage<MyCourse> p=new Page<>(page,pageSize);
        IPage<MyCourse> pageRes = this.page(p, lqw);
        long total = pageRes.getTotal();
        List<MyCourse> records = pageRes.getRecords();
        if(records.isEmpty()){
            return Result.success(new PaginationResult<>(Collections.emptyList(), 0L));
        }
        List<MyCourseVo> result=new ArrayList<>();
        for (MyCourse record : records) {
            String courseId = record.getCourseId();
            CourseFeignVo courseBaseInfo = courseClient.getById(courseId); //获取课程基本信息

            String curChapterId = record.getCurChapterId();
            String curSectionId = record.getCurSectionId();
            StudyProgress studyProgress = courseClient.getStudyProgress(courseId, curChapterId, curSectionId);//获取课程进度
            MyCourseVo myCourseVo = BeanUtil.copyProperties(courseBaseInfo, MyCourseVo.class);
            myCourseVo.setProgress(studyProgress);
            Integer teacherId = courseBaseInfo.getTeacherId();
            String teacherName = userClient.getTeacherById(teacherId).getName();
            myCourseVo.setTeacherName(teacherName);
            result.add(myCourseVo);
        }
        return Result.success(new PaginationResult<>(result, total));
    }

    @Override
    public Result getMyCourseDetail(String courseId) {
        String studentId = SecurityContext.getUser().getId();
        LambdaQueryWrapper<MyCourse> lqw=new LambdaQueryWrapper<>();
        lqw.eq(MyCourse::getStudentId,studentId);
        lqw.eq(MyCourse::getCourseId,courseId);
        MyCourse myCourse = getOne(lqw);
        if(myCourse==null) return Result.error("课程不存在!");
        CourseDetail courseBaseInfo = courseClient.getCourseDetail(courseId);
        Integer mainCategoryId = courseBaseInfo.getMainCategoryId();
        Integer subCategoryId = courseBaseInfo.getSubCategoryId();
        Map<String, String> courseCategoryMap = courseClient.getCourseCategoryName(mainCategoryId, subCategoryId);
        String mainCategoryName = courseCategoryMap.get("mainCategoryName"); //课程主分类名称
        String subCategoryName = courseCategoryMap.get("subCategoryName");  //课程子分类名称
        //课程学习进度
        String curChapterId = myCourse.getCurChapterId();
        String curSectionId = myCourse.getCurSectionId();
        StudyProgress studyProgress = courseClient.getStudyProgress(courseId, curChapterId, curSectionId);
        MyCourseDetailVo result = BeanUtil.copyProperties(courseBaseInfo, MyCourseDetailVo.class);
        result.setLastLearnTime(myCourse.getLastLearnTime());
        result.setMainCategoryName(mainCategoryName);
        result.setSubCategoryName(subCategoryName);
        result.setVideoProgress(myCourse.getProgress());
        result.setTeacherName(courseBaseInfo.getTeacherInfo().getName());
        result.setStudyProgress(studyProgress);
        return Result.success(result);
    }

    @Override
    public Result saveProgress(MyCourse myCourse) {
        String curChapterId = myCourse.getCurChapterId();
        String curSectionId = myCourse.getCurSectionId();
        String studentId = myCourse.getStudentId();
        String courseId = myCourse.getCourseId();
        Byte videoProgress = myCourse.getProgress();
        LambdaUpdateWrapper<MyCourse> luw=new LambdaUpdateWrapper<>();
        luw.eq(MyCourse::getStudentId,studentId);
        luw.eq(MyCourse::getCourseId,courseId);
        luw.set(StringUtils.isNotBlank(curChapterId),MyCourse::getCurChapterId,curChapterId);
        luw.set(StringUtils.isNotBlank(curSectionId),MyCourse::getCurSectionId,curSectionId);
        luw.set(StringUtils.isNotBlank(videoProgress.toString()),MyCourse::getProgress,videoProgress);
        luw.set(MyCourse::getLastLearnTime,LocalDateTime.now());
        update(luw);
        return Result.success();
    }

    @Override
    public Result getProgress(String courseId) {
        String studentId = SecurityContext.getUser().getId();
        LambdaQueryWrapper<MyCourse> lqw=new LambdaQueryWrapper<>();
        lqw.eq(MyCourse::getStudentId,studentId);
        lqw.eq(MyCourse::getCourseId,courseId);
        MyCourse one = getOne(lqw);
        String curChapterId = one.getCurChapterId();
        if(curChapterId==null){
            return Result.success();
        }
        MyCourseStudyProgress progress=new MyCourseStudyProgress();
        progress.setProgress(one.getProgress());
        progress.setCurChapterId(curChapterId);
        progress.setCurSectionId(one.getCurSectionId());
        return Result.success(progress);
    }

    @Override
    public Result getStudentCourses(StudentDetailDto dto) {
        PaginationResult<CourseForTeacherPublish> result=new PaginationResult<>(Collections.emptyList(),0L);
        Page<MyCourse> p=new Page<>(dto.getPage(),dto.getPageSize());
        LambdaQueryWrapper<MyCourse> lqw=new LambdaQueryWrapper<>();
        lqw.eq(MyCourse::getStudentId,dto.getUserId());
        Page<MyCourse> page = this.page(p, lqw);
        List<MyCourse> records = page.getRecords();
        if(records==null||records.isEmpty()){
            return Result.success(result);
        }
        List<String> courseIds = records.stream().map(MyCourse::getCourseId).toList();
        List<CourseForTeacherPublish> studentBuyCourses = courseClient.getStudentBuyCourses(courseIds);
        long total = page.getTotal();
        result.setData(studentBuyCourses);
        result.setTotal(total);
        return Result.success(result);
    }



    private void addToWareHouseUnlock(String key){
        redisTemplate.execute(ADD_TO_WAREHOUSE_UNLOCK_SCRIPT, Collections.singletonList(key),RANDOM_IDENTITY+Thread.currentThread().getId());
    }
}
