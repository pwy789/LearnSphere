package com.pwy.service.impl;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.clients.MediaClient;
import com.pwy.clients.UserClient;
import com.pwy.common.CustomException;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.constants.LocalMessageBusinessTypeConstant;
import com.pwy.constants.RabbitMqConstant;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.*;
import com.pwy.entity.dto.*;
import com.pwy.entity.other.Outline;
import com.pwy.entity.other.SectionVideo;
import com.pwy.entity.other.Sections;
import com.pwy.entity.other.ChapterSectionVideoId;
import com.pwy.entity.pojo.*;
import com.pwy.entity.vo.*;
import com.pwy.enums.CourseStatusEnum;
import com.pwy.enums.LocalMessageStatusEnum;
import com.pwy.enums.OrderRuleEnum;
import com.pwy.repository.CourseRepository;
import com.pwy.repository.LocalMessageRepository;
import com.pwy.service.*;
import com.pwy.utils.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePropertiesBuilder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CourseServiceImpl extends ServiceImpl<CourseRepository, Course> implements CourseService {
    @Autowired
    private SubCategoryService subCategoryService;
    @Autowired
    private MediaClient mediaClient;

    @Autowired
    private UserClient userClient;
    @Autowired
    private CourseChapterService courseChapterService;
    @Autowired
    private CourseSectionService courseSectionService;
    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private  CategoryService categoryService;

    @Autowired
    private LocalMessageRepository localMessageRepository;

    //缓存穿透脚本
    private static final DefaultRedisScript<Long> CACHE_PENETRATE_SCRIPT;


    static {
        //解决缓存穿透脚本，缓存空值
        CACHE_PENETRATE_SCRIPT =new DefaultRedisScript<>();
        CACHE_PENETRATE_SCRIPT.setScriptText("" +
                "local courseBaseKey=KEYS[1]\n" +
                "\n" +
                "local changeFulKey=KEYS[2]\n" +
                "\n" +
                "local ttl=ARGV[1]\n" +
                "\n" +
                "local changeFulField=ARGV[2]\n" +
                "\n" +
                "redis.call('SET',courseBaseKey,\"\",\"EX\",ttl)\n" +
                "\n" +
                "redis.call('HSET',changeFulKey,changeFulField,\"\")\n" +
                "\n" +
                "redis.call('EXPIRE',changeFulKey,ttl)\n" +
                "\n" +
                "return 1");
        CACHE_PENETRATE_SCRIPT.setResultType(Long.class);

    }
    @Override
    public Result saveCourseToDraft(CourseSave courseSave) {
        //用这个实体类去校验课程基本信息
        Course courseCheck = BeanUtil.copyProperties(courseSave, Course.class);
        Result checkRes = courseBaseInfoCheck(courseCheck);
        if(checkRes.getCode()<200||checkRes.getCode()>=300){
            return Result.error(checkRes.getMessage());
        }
        //校验课程大纲
        List<Outline> outline = courseSave.getOutline();
        for (Outline chapter : outline) {
            String chapterTitle = chapter.getTitle();
            if(StringUtils.isBlank(chapterTitle)) return Result.error("章名称不能为空!");
            if(chapter.getSections().isEmpty()) return Result.error("一个章至少要包含一个节");
            List<Sections> sections = chapter.getSections();
            for (Sections section : sections) {
                String sectionTitle = section.getTitle();
                //校验视频资源是否存在
                String videoId = section.getVideoId();
                boolean isExist = mediaClient.checkVideoExist(videoId);
                if(!isExist) return Result.error("视频资源不存在");
                if(StringUtils.isBlank(sectionTitle)) return Result.error("节名称不能为空!");

            }
        }
        //校验都通过,可以开始保存课程了
        CourseService proxy =(CourseService) AopContext.currentProxy();
        try {
            proxy.saveCourse(courseSave);

        }catch (Exception e){
            e.printStackTrace();
            throw new CustomException("课程保存失败");

        }
        return Result.success("课程已成功保存至草稿箱");

    }
    @Transactional
    public void saveCourse(CourseSave courseSave){
     Course course=new Course();
     course.setName(courseSave.getName());
     course.setCoverUrl(courseSave.getCoverUrl());
     course.setTeacherId(Integer.valueOf(SecurityContext.getUser().getId()));
     course.setOverview(courseSave.getOverview());
     course.setPreKnowledge(courseSave.getPreKnowledge());
     course.setStartTime(courseSave.getStartTime());
     course.setSubCategoryId(courseSave.getSubCategoryId());
     course.setStatus(CourseStatusEnum.COURSE_DRAFT.getCode());
        if(courseSave.getPrice()!=null){
            course.setPrice(courseSave.getPrice());
        }
        //保存课程
        save(course);
        String courseId = course.getId();
        //保存课程章节部分
        List<Outline> outline = courseSave.getOutline();
        for (int i=0;i<outline.size();i++) {
            CourseChapter cc=new CourseChapter();
            cc.setCourseId(courseId);
            cc.setTitle(outline.get(i).getTitle());
            cc.setSort(i+1);
           courseChapterService.save(cc);
            List<Sections> sectionList = outline.get(i).getSections();
            for(int j=0;j<sectionList.size();j++){
                String sectionTitle = sectionList.get(j).getTitle();
                String videoId = sectionList.get(j).getVideoId();

                CourseSection cs=new CourseSection();
                cs.setTitle(sectionTitle);
                cs.setChapterId(cc.getId());
                cs.setVideoId(videoId);
                cs.setSort(j+1);
                cs.setVideoName(sectionList.get(j).getVideoName());
                courseSectionService.save(cs);
            }
        }
    }

    @Override
    public Result SearchDraftList(DraftSearchCondition condition) {
        Page<Course> p=new Page<>(condition.getPage(),condition.getPageSize());
        LambdaQueryWrapper<Course> lqwCourse=new LambdaQueryWrapper<>();
        lqwCourse.eq(Course::getStatus,CourseStatusEnum.COURSE_DRAFT.getCode());
        lqwCourse.eq(Course::getTeacherId,Integer.valueOf(SecurityContext.getUser().getId()));
        lqwCourse.orderByDesc(Course::getUpdateTime);
        if(StringUtils.isNotBlank(condition.getName())){
            lqwCourse.like(Course::getName,condition.getName());
        }
        if(StringUtils.isNotBlank(condition.getSubCategoryId())){
            lqwCourse.eq(Course::getSubCategoryId,condition.getSubCategoryId());
        }
        Page<Course> pageResult = page(p, lqwCourse);
        //总的数据量
        long total = pageResult.getTotal();
        List<Course> courses = pageResult.getRecords();
        List<DraftBaseInfo> dbi = BeanUtil.copyToList(courses, DraftBaseInfo.class);
        PaginationResult<DraftBaseInfo> result=new PaginationResult<>();
        if(courses.isEmpty()){
            result.setTotal(0L);
            result.setData(Collections.emptyList());
            return Result.success(result);
        }
        result.setTotal(total);
        result.setData(dbi);
        return Result.success(result);
    }

    @Override
    public Result getOutline(String id) {
        List<CourseOutline> result = getCourseOutlines(id);
        return Result.success(result);
    }

    public List<CourseOutline> getCourseOutlines(String id) {
        // TODO: 2025-06-14 拿到章、节、视频id关联数据
        List<ChapterSectionVideoId> csv = courseRepository.getChapterSectionVideoIdInfo(id);
        //根据章id进行分组，每一组就是一个章节
        Map<String, List<ChapterSectionVideoId>> groups = csv.stream().collect(Collectors.groupingBy(ChapterSectionVideoId::getChapterId, LinkedHashMap::new,Collectors.toList()));
        //结果集
        List<CourseOutline> result=new ArrayList<>();

        for (Map.Entry<String, List<ChapterSectionVideoId>> entry : groups.entrySet()) {
            String chapterId = entry.getKey(); //章id
            List<ChapterSectionVideoId> value = entry.getValue();
            String chapterTitle = value.get(0).getChapterTitle(); //章标题
            List<SectionVideo> svList=new ArrayList<>();
            for (ChapterSectionVideoId item : value) {
                String sectionId = item.getSectionId(); //节id
                String sectionTitle = item.getSectionTitle(); //节标题
                String videoId = item.getVideoId();

                svList.add(new SectionVideo(sectionId,sectionTitle,videoId,item.getVideoName()));
            }
            result.add(new CourseOutline(chapterId,chapterTitle,svList));
        }
        return result;
    }

    @Transactional
    @Override
    public Result updateDraft(DraftUpdate draftUpdate) {
        //课程基本信息校验
        Course baseInfo = draftUpdate.getCourseBaseInfo();
        Result checkRes = courseBaseInfoCheck(baseInfo);
        if(checkRes.getCode()<200||checkRes.getCode()>=300){
            return Result.error(checkRes.getMessage());
        }
       //更新课程的基本信息
        LambdaUpdateWrapper<Course> courseBaseLqw=new LambdaUpdateWrapper<>();
        courseBaseLqw.eq(Course::getId,baseInfo.getId());
        courseBaseLqw.set(Course::getName,baseInfo.getName());
        courseBaseLqw.set(Course::getSubCategoryId,baseInfo.getSubCategoryId());
        courseBaseLqw.set(Course::getOverview,baseInfo.getOverview());
        courseBaseLqw.set(Course::getPreKnowledge,baseInfo.getPreKnowledge());
        courseBaseLqw.set(Course::getCoverUrl,baseInfo.getCoverUrl());
        if(baseInfo.getPrice()==null){
             courseBaseLqw.set(Course::getPrice,null);
        }else {
            courseBaseLqw.set(Course::getPrice,baseInfo.getPrice());
        }

        courseBaseLqw.set(Course::getStartTime,baseInfo.getStartTime());
        update(courseBaseLqw);
        //章更新
        List<CourseChapter> chaptersUpdate = draftUpdate.getChapterUpdateOperate();
        if(!chaptersUpdate.isEmpty()){
            for (CourseChapter item : chaptersUpdate) {
                LambdaUpdateWrapper<CourseChapter> lqwCourseChapter=new LambdaUpdateWrapper<>();
                lqwCourseChapter.set(CourseChapter::getTitle,item.getTitle());
                lqwCourseChapter.set(CourseChapter::getSort,item.getSort());
                lqwCourseChapter.eq(CourseChapter::getId,item.getId());
                courseChapterService.update(lqwCourseChapter);
            }
        }
        //章删除
        List<String> chapterDelOperate = draftUpdate.getChapterDelOperate();
        if(!chapterDelOperate.isEmpty()){
            courseChapterService.removeBatchByIds(chapterDelOperate);
        }
        //节删除
        List<String> sectionDelOperate = draftUpdate.getSectionDelOperate();
        if(!sectionDelOperate.isEmpty()){
            courseSectionService.removeBatchByIds(sectionDelOperate);
        }
        // 章节新增
        List<ChapterSectionAddOperate> chapterSectionAddOperate = draftUpdate.getChapterSectionAddOperate();
           if(!chapterSectionAddOperate.isEmpty()){
               for (ChapterSectionAddOperate sectionAddOperate : chapterSectionAddOperate) {
                   String chapterTitle = sectionAddOperate.getTitle();
                   Integer chapterSort = sectionAddOperate.getSort();
                   String courseId = baseInfo.getId();
                   CourseChapter chapter=new CourseChapter(chapterTitle,courseId,chapterSort);
                   courseChapterService.save(chapter);
                   List<SectionBySort> sections = sectionAddOperate.getSections();
                   for (SectionBySort section : sections) {
                       String videoId = section.getVideoId();
                       //检查视频资源是否存在
                       boolean isExist = mediaClient.checkVideoExist(videoId);
                       if(!isExist){
                           throw new CustomException("视频资源不存在");
                       }
                       Integer sectionSort = section.getSort();
                       String sectionTitle = section.getTitle();
                       String videoName = section.getVideoName();
                       String chapterId = chapter.getId();
                       CourseSection courseSection=new CourseSection(sectionTitle,chapterId,sectionSort,videoId,videoName);
                       courseSectionService.save(courseSection);

                   }
               }
           }
        // 节新增
        List<CourseSection> courseSections = draftUpdate.getSectionAddOperate();
           if(!courseSections.isEmpty()){
           //批量插入
           courseSectionService.batchInsertSection(courseSections);
           }
        // 节修改
        List<CourseSection> sectionsUpdate = draftUpdate.getSectionUpdateOperate();
           if(!sectionsUpdate.isEmpty()){
               for (CourseSection courseSection : sectionsUpdate) {
                   String videoId = courseSection.getVideoId();
                   //检查视频资源是否存在
                   boolean isExist = mediaClient.checkVideoExist(videoId);
                   if(!isExist) throw new CustomException("视频资源不存在");
                   courseSectionService.updateById(courseSection);
               }
           }
        return Result.success("修改成功");

    }

    @Transactional
    @Override
    public Result delDraft(String id) {
        // 根据id删除课程基本信息
        removeById(id);
        //根据课程id删除章,根据章id删除节
        LambdaQueryWrapper<CourseChapter> lqwChapter=new LambdaQueryWrapper<>();
        lqwChapter.eq(CourseChapter::getCourseId,id);
        lqwChapter.select(CourseChapter::getId); //章id
        List<String> chapterIds = courseChapterService.list(lqwChapter).stream().map(CourseChapter::getId).toList();
        //删除章
        courseChapterService.remove(lqwChapter);
        LambdaQueryWrapper<CourseSection> lqwSection=new LambdaQueryWrapper<>();
        lqwSection.in(CourseSection::getChapterId,chapterIds);
        courseSectionService.remove(lqwSection);
        return Result.success("删除成功!");
    }

    @Override
    public boolean removeVideoById(String videoId, List<String> courseIds) {
        String res = courseRepository.removeVideoById(videoId, courseIds);
        return res==null;
    }

    @Override
    public Result searchCourseByCondition(CourseSearch condition) {
        Page<Course> pageInfo=new Page<>(condition.getPage(),condition.getPageSize());
        LambdaQueryWrapper<Course> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Course::getTeacherId,Integer.valueOf(SecurityContext.getUser().getId()));
        lqw.like(StringUtils.isNotBlank(condition.getName()),Course::getName,condition.getName());
        lqw.eq(condition.getSubCategoryId()!=null,Course::getSubCategoryId,condition.getSubCategoryId());
        if(condition.getStatus()!=0){
            lqw.eq(Course::getStatus,condition.getStatus());
        }else {
            //等于0就是查询除了草稿的课程
            lqw.ne(Course::getStatus,0);
        }
        if(StringUtils.isNotBlank(condition.getSort())){
            if(condition.getField().equals("createTime")) lqw.orderBy(true,condition.getSort().equals(OrderRuleEnum.FIELD_ASC.getSort()),Course::getCreateTime);
            if(condition.getField().equals("updateTime")) lqw.orderBy(true,condition.getSort().equals(OrderRuleEnum.FIELD_ASC.getSort()),Course::getUpdateTime);
            if(condition.getField().equals("startTime")) lqw.orderBy(true,condition.getSort().equals(OrderRuleEnum.FIELD_ASC.getSort()),Course::getStartTime);
        }
        long total = page(pageInfo, lqw).getTotal();
        List<Course> courseList = page(pageInfo, lqw).getRecords();
        List<CourseVo> cvs = BeanUtil.copyToList(courseList, CourseVo.class);
        PaginationResult<CourseVo> pr=new PaginationResult<>();

        if(cvs.isEmpty()){
            pr.setTotal(0L);
            pr.setData(Collections.emptyList());
            return Result.success(pr);
        }
       Map<String,List<CourseVo>> subMap=new HashMap<>();
        List<String> ids=new ArrayList<>();
        for (CourseVo cv : cvs) {
            String key = cv.getSubCategoryId();
            String courseId = cv.getId();
            subMap.computeIfAbsent(key,k ->new ArrayList<>()).add(cv);
            ids.add(key);
            List<CourseOutline> outline = getCourseOutlines(courseId);
            cv.setOutline(outline);
        }
        LambdaUpdateWrapper<SubCategory> lqwSub=new LambdaUpdateWrapper<>();
        lqwSub.in(SubCategory::getId,ids);
        List<SubCategory> subList = subCategoryService.list(lqwSub);
        for (SubCategory subCategory : subList) {
            List<CourseVo> courseVos = subMap.get(subCategory.getId().toString());

          for (CourseVo courseVo : courseVos) {
                courseVo.setMainCategoryId(subCategory.getCategoryId().toString());
            }
        }

        pr.setTotal(total);
        pr.setData(cvs);
        return Result.success(pr);
    }

    @Override
    public Result updateCourseToDraft(String id) {
           //  判断课程是否是审核未通过或者待发布
        Course course = getById(id);
        short courseStatus = course.getStatus();
        if(courseStatus!=CourseStatusEnum.COURSE_FAIL.getCode()&&courseStatus!=CourseStatusEnum.COURSE_PENDING_PUBLISH.getCode()){
            return Result.error("课程状态不允许变更!");
        }

        course.setStatus(CourseStatusEnum.COURSE_DRAFT.getCode());
        updateById(course);
        return Result.success("课程已移至草稿箱!");
    }

    @Override
        public Result updateDraftToUnderReview(String id) {
        //判断课程的状态是否是草稿
        Course course = getById(id);
        short courseStatus = course.getStatus();
        if(courseStatus!=CourseStatusEnum.COURSE_DRAFT.getCode()) return  Result.error("课程状态不允许变更!");
        course.setStatus(CourseStatusEnum.COURSE_UNDER_REVIEW.getCode());
        updateById(course);
        return Result.success("课程已提交审核!");
    }

    @Override
    public Result searchCourseForAdmin(SearchCondition searchCondition) {
        Page<Course> pageInfo=new Page<>(searchCondition.getPage(),searchCondition.getPageSize());
        String name = searchCondition.getName();
        LambdaQueryWrapper<Course> lqw=new LambdaQueryWrapper<>();
        lqw.like(StringUtils.isNotBlank(name),Course::getName,name);
        String subCategoryId = searchCondition.getSubCategoryId();
        lqw.eq(StringUtils.isNotBlank(subCategoryId),Course::getSubCategoryId,subCategoryId);
        lqw.eq(StringUtils.isNotBlank(searchCondition.getTeacherId()),Course::getTeacherId,searchCondition.getTeacherId());
        Short status = searchCondition.getStatus();
        if(StringUtils.isNotBlank(searchCondition.getSort())){
            if(searchCondition.getField().equals("createTime")) lqw.orderBy(true,searchCondition.getSort().equals(OrderRuleEnum.FIELD_ASC.getSort()),Course::getCreateTime);
            if(searchCondition.getField().equals("updateTime")) lqw.orderBy(true,searchCondition.getSort().equals(OrderRuleEnum.FIELD_ASC.getSort()),Course::getUpdateTime);
            if(searchCondition.getField().equals("startTime")) lqw.orderBy(true,searchCondition.getSort().equals(OrderRuleEnum.FIELD_ASC.getSort()),Course::getStartTime);
        }
        if(status==0){
            //等于0，是获取非草稿的课程数据
            lqw.ne(Course::getStatus,status);
        }else {
            lqw.eq(Course::getStatus,status);
        }
        Page<Course> page = page(pageInfo, lqw);
        PaginationResult<CourseVo> result=new PaginationResult<>();
        long total = page.getTotal();
        List<Course> records = page.getRecords();

        if(records.isEmpty()){
            result.setTotal(0L);
            result.setData(Collections.emptyList());
            return Result.success(result);
        }
      List<CourseVo> courseVos=new ArrayList<>();
        for (Course record : records) {
            Integer teacherId = record.getTeacherId();
            TeacherVo teacherVo = userClient.getTeacherById(teacherId);
            CourseVo courseVo = BeanUtil.copyProperties(record, CourseVo.class);
            courseVo.setTeacherInfo(teacherVo);
            courseVo.setMainCategoryId(subCategoryService.getById(record.getSubCategoryId()).getCategoryId().toString());
            List<CourseOutline> outline = getCourseOutlines(record.getId());
            courseVo.setOutline(outline);
            courseVos.add(courseVo);
        }
        result.setTotal(total);
        result.setData(courseVos);
        return Result.success(result);
    }

    @Override
    public Result getCourseById(String id) {
        Course course = getById(id); //课程基本信息
        Integer teacherId = course.getTeacherId();
        TeacherVo teacherVo = userClient.getTeacherById(teacherId); //老师信息
        List<CourseOutline> outlines= getCourseOutlines(id); //课程大纲信息
        CourseVo result = BeanUtil.copyProperties(course, CourseVo.class);
        result.setTeacherInfo(teacherVo);
        result.setOutline(outlines);
        return Result.success(result);
    }

    @Override
    public Result unPassed(String id, String reason) {
        if(StringUtils.isBlank(reason)) return Result.error("请输入不通过原因!");
        //只有审核中的课程才可以修改为审核失败
        Course course = getById(id);
        short courseStatus = course.getStatus();
        if(courseStatus!=CourseStatusEnum.COURSE_UNDER_REVIEW.getCode()){
            return Result.error("该课程不允许修改状态!");
        }
        //修改课程状态
        course.setStatus(CourseStatusEnum.COURSE_FAIL.getCode());
        course.setReason(reason);

        return updateById(course)?Result.success("修改成功!"):Result.error("修改失败,请稍后重试!");
    }

    @Override
    public Result pass(String id) {
       // 只要审核中的课程才可以通过
        Course course = getById(id);
        short courseStatus = course.getStatus();
        if(courseStatus!=CourseStatusEnum.COURSE_UNDER_REVIEW.getCode()){
            return Result.error("该课程不允许修改状态!");
        }
        // 将课程修改为待发布
        LambdaUpdateWrapper<Course> luw=new LambdaUpdateWrapper<>();
        String reason = course.getReason();
        if(StringUtils.isNotBlank(reason)) luw.set(Course::getReason,null);
        luw.set(Course::getStatus,CourseStatusEnum.COURSE_PENDING_PUBLISH.getCode());
        luw.eq(Course::getId,id);
       return update(luw)?Result.success("修改成功"):Result.error("修改失败,请稍后重试");
    }

    @Override
    public Result stopSale(String id) {
        //只有已发布的课程才可以下架
        Course course = getById(id);
        short courseStatus = course.getStatus();
        if(courseStatus!=CourseStatusEnum.COURSE_PUBLISHED.getCode()){
            return Result.error("该课程不允许修改状态!");
        }
        course.setStatus(CourseStatusEnum.COURSE_PENDING_PUBLISH.getCode());

        return  updateById(course)?Result.success("修改成功!"):Result.error("修改失败,请稍后重试");
    }
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result publishCourse(String id) {
        //只有状态为待发布的课程才可以发布
        Course course = getById(id);
        short courseStatus = course.getStatus();
        if(courseStatus!=CourseStatusEnum.COURSE_PENDING_PUBLISH.getCode()){
            return Result.error("该课程不允许修改状态!");
        }
        course.setStatus(CourseStatusEnum.COURSE_PUBLISHED.getCode());
        boolean isSuccess = updateById(course);
        if(!isSuccess) return Result.error("课程发布失败,请稍后重试");
        //todo 写入本地消息
        String exchange = RabbitMqConstant.PUBLISH_COURSE_EXCHANGE;
        LocalMessage localMessage = new LocalMessage();
        String messageId = UUID.randomUUID().toString(true);
        localMessage.setMessageId(messageId); //消息唯一id
        localMessage.setBusinessId(id); //业务id
        localMessage.setBusinessType(LocalMessageBusinessTypeConstant.COURSE_PUBLISH); //业务类型
        LocalDateTime now = LocalDateTime.now();
        localMessage.setCreateTime(now);
        localMessage.setUpdateTime(now);
        localMessage.setLastSendTime(now);
        String content = JSONUtil.toJsonStr(id);
        localMessage.setMessageContent(content); //Json格式消息内容
        localMessage.setExchange(exchange);  //交换机
        localMessage.setMessageStatus(LocalMessageStatusEnum.TO_BE_CONSUMED); //待消费状态
        localMessageRepository.insert(localMessage);
        //封装MQ消息实体
        Message message=new Message(content.getBytes(), MessagePropertiesBuilder.newInstance().setMessageId(messageId).build());
        //将课程添加到索引以及缓存中
        rabbitTemplate.convertAndSend(exchange,"",message);
        return Result.success("课程发布成功!");
    }

    @Override
    public Result getCourseDetail(String courseId) {
        //首先查询课程缓存是否存在
         String BaseKey= RedisConstant.COURSE_DETAIL_KEY_PRE+courseId;
         String changefulKey = RedisConstant.COURSE_CHANGEFUL_KEY_PRE + courseId;
         CourseToCache courseInfo;
         Map<Object,Object> changefulInfoMap;
         //只有两者的缓存都不为空时才不需要重建缓存
        String cacheStr;
         if((cacheStr=redisTemplate.opsForValue().get(BaseKey))!=null&&
                 !(changefulInfoMap=redisTemplate.opsForHash().entries(changefulKey)).isEmpty()){
             courseInfo=JSONUtil.toBean(cacheStr,CourseToCache.class);
          CourseChangeFulInfo changeFulInfo=BeanUtil.mapToBean(changefulInfoMap,CourseChangeFulInfo.class,false, CopyOptions.create());
             courseInfo.setJoinNumber(changeFulInfo.getJoinNumber());
             courseInfo.setRemarkCount(changeFulInfo.getRemarkCount());
          return Result.success(courseInfo);
         }
         //需要缓存重建
         Course course = getById(courseId);
         if(course==null){
             //缓存一个空数据(缓存穿透)
             List<String> arr=new ArrayList<>();
             arr.add(BaseKey);
             arr.add(changefulKey);
             redisTemplate.execute(CACHE_PENETRATE_SCRIPT,arr,RedisConstant.COURSE_DETAIL_KEY_TTL.toString(),RedisConstant.COURSE_CHANGEFUL_FIELD_JOINNUMBER);
             return Result.error("课程不存在!");
         }
        String lockKey = RedisConstant.COURSE_CACHE_REBUILD_LOCK_PRE + courseId;
        RLock lock = redissonClient.getLock(lockKey);
        int retryCount=0;
        while (retryCount<=5){
            try {
                if(lock.tryLock()){
                    //dbl check
                    String cacheStrDbl;
                    if((cacheStrDbl=redisTemplate.opsForValue().get(BaseKey))!=null&&
                            !(changefulInfoMap=redisTemplate.opsForHash().entries(changefulKey)).isEmpty()){
                        courseInfo=JSONUtil.toBean(cacheStrDbl,CourseToCache.class);
                        CourseChangeFulInfo changeFulInfo=BeanUtil.mapToBean(changefulInfoMap,CourseChangeFulInfo.class,false, CopyOptions.create());
                        courseInfo.setJoinNumber(changeFulInfo.getJoinNumber());
                        courseInfo.setRemarkCount(changeFulInfo.getRemarkCount());
                        return Result.success(courseInfo);

                    }
                    log.info("缓存重建中...");
                    CourseToCache courseToCache = BeanUtil.copyProperties(course, CourseToCache.class);
                    Integer subCategoryId = course.getSubCategoryId();
                    Integer mainCategoryId = subCategoryService.getById(subCategoryId).getCategoryId();
                    courseToCache.setMainCategoryId(mainCategoryId.toString());
                    Integer teacherId = course.getTeacherId();
                    TeacherVo teacherVo = userClient.getTeacherById(teacherId);
                    courseToCache.setTeacherName(teacherVo.getName());
                    courseToCache.setSchool(teacherVo.getSchool());
                    courseToCache.setAvatar(teacherVo.getAvatar());
                    //设置大纲数据
                    List<OutlinesTitleVo> otv = getOutlinesTitleVos(courseId);
                    courseToCache.setOutlines(otv);
                    //将数据加入缓存
                    rabbitTemplate.convertAndSend(RabbitMqConstant.COURSE_TO_CACHE_EXCHANGE,"",courseToCache);
                    return Result.success(courseToCache);

                }else {
                    retryCount++;
                        Thread.sleep(50);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }finally {
                if(lock.isHeldByCurrentThread()){
                    lock.unlock();
                }
            }
        }
        return Result.error("服务器繁忙，请稍后重试！");
    }

    public List<OutlinesTitleVo> getOutlinesTitleVos(String courseId) {
        List<OutlinesTitle> outline = courseRepository.getOutlineByCourseId(courseId);
        LinkedHashMap<String, List<OutlinesTitle>> group = outline.stream().collect(Collectors.groupingBy(OutlinesTitle::getChapterId, LinkedHashMap::new, Collectors.toList()));
        List<OutlinesTitleVo> otv=new ArrayList<>();
        for (Map.Entry<String, List<OutlinesTitle>> entry : group.entrySet()) {
            List<OutlinesTitle> value = entry.getValue();
            String chapterTitle = value.get(0).getChapterTitle();
            List<String> sectionTitles = value.stream().map(OutlinesTitle::getSectionTitle).toList();
            otv.add(new OutlinesTitleVo(chapterTitle,sectionTitles));
        }
        return otv;
    }

    @Override
    public Result getFineCourse() {
        //查询出参数人数最多的5个课程
        LambdaUpdateWrapper<Course> lqw=new LambdaUpdateWrapper<>();
        lqw.orderByDesc(Course::getJoinNumber);
        lqw.last("LIMIT 5");
        List<Course> courses = this.list(lqw);
        if(courses==null||courses.isEmpty()) return Result.success(Collections.emptyList());
        List<CourseFine> result=new ArrayList<>();
        for (Course c : courses) {
            CourseFine cf = BeanUtil.copyProperties(c, CourseFine.class);
            Integer subCategoryId = c.getSubCategoryId();
            SubCategory subCategory = subCategoryService.getById(subCategoryId);
            String subName = subCategory.getName();
            cf.setSubCategoryName(subName);
            Integer categoryId = subCategory.getCategoryId();
            String mainName = categoryService.getById(categoryId).getName();
            cf.setMainCategoryName(mainName);
            result.add(cf);
        }
        return Result.success(result);
    }

    @Override
    public Result getPublishedCourse() {
        LambdaQueryWrapper<Course> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Course::getTeacherId,SecurityContext.getUser().getId());
        lqw.eq(Course::getStatus,CourseStatusEnum.COURSE_PUBLISHED.getCode());
        List<Course> courses = this.list(lqw);
        List<CourseFine> result = courses.stream().map(course -> {
            CourseFine cf = new CourseFine();
            cf.setId(course.getId());
            cf.setName(course.getName());
            return cf;
        }).toList();
        return Result.success(result);
    }

    @Override
    public Result getCourseByLikeQuery(String name) {
        LambdaQueryWrapper<Course> lqw=new LambdaQueryWrapper<>();
        lqw.like(Course::getName,name);
        List<Course> courses = this.list(lqw);
        if(courses==null){
            return Result.success(Collections.emptyList());
        }
        return Result.success(BeanUtil.copyToList(courses,CourseFeignVo.class));
    }

    @Override
    public Result getCourseListBySubId(String subId) {
        if(StringUtils.isNotBlank(subId)){
            LambdaQueryWrapper<Course> lqw=new LambdaQueryWrapper<>();
            lqw.eq(Course::getSubCategoryId,Integer.valueOf(subId));
            List<Course> courses = this.list(lqw);
            return Result.success(courses);
        }
        return Result.success(Collections.emptyList());
    }

    //课程基本信息校验
    private Result courseBaseInfoCheck(Course course){
        //课程名称校验,不为空即可
        String name = course.getName().trim();
        if(StringUtils.isBlank(name)) return  Result.error("请填写课程名称!");
        //课程概述校验,不能为空且不超过 2500 字
        String overview = course.getOverview();
        if (StringUtils.isBlank(overview)||overview.length()>2500) return Result.error("课程概述不能为空且不多于2500字!");
        //课程预备知识校验,不能为空且不超过 500 字
        String preKnowledge = course.getPreKnowledge();
        if(StringUtils.isBlank(preKnowledge)||preKnowledge.length()>500) return Result.error("课程预备知识不能为空且不多于500字!");
        //校验开课时间
        LocalDateTime startTime = course.getStartTime();
        if(startTime==null) return Result.error("请设置合理的开课时间!");
        //校验课程的费用是否合法,0-9999.9元
        if(course.getPrice()!=null){
            String coursePriceReg="^\\d{1,4}(\\.\\d)?$";
            String price = course.getPrice().toString();
            if(!price.matches(coursePriceReg)) return Result.error("课程价格设置不合理!");
        }

        //课程分类校验,需要判断是否存在这个分类
        Integer subCategoryId = course.getSubCategoryId();
        SubCategory isExist = subCategoryService.getById(subCategoryId);
        if(isExist==null) return Result.error("课程分类不存在!");
        //课程封面校验,检查图片在服务器中是否存在
        String coverUrl = course.getCoverUrl();
        if(!mediaClient.checkImageExist(coverUrl)) return Result.error("课程封面不存在!");
      return Result.success();
    }

}
