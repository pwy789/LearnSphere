package com.pwy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.clients.UserClient;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.entity.StudentVo;
import com.pwy.entity.dto.CreateRemark;
import com.pwy.entity.dto.GetReplyParams;
import com.pwy.entity.dto.RootRemarkQuery;
import com.pwy.entity.other.RemarkFile;
import com.pwy.entity.pojo.Course;
import com.pwy.entity.pojo.CourseRemark;
import com.pwy.entity.vo.RemarkShow;
import com.pwy.repository.CourseRemarkRepository;
import com.pwy.service.CourseRemarkService;
import com.pwy.service.CourseService;
import com.pwy.utils.SecurityContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseRemarkServiceImpl extends ServiceImpl<CourseRemarkRepository, CourseRemark> implements CourseRemarkService {
    @Autowired
    private UserClient userClient;
    @Autowired
    private CourseService courseService;
    @Autowired
    private CourseRemarkRepository courseRemarkRepository;
    @Transactional
    @Override
    public Result createARemark(CreateRemark params) {
        //基础字段赋值
        CourseRemark cr=new CourseRemark();
        cr.setCourseId(params.getCourseId());
        cr.setContent(params.getContent());
        cr.setCommentTime(LocalDateTime.now());
        cr.setStar(params.getStar());
        String userId = SecurityContext.getUser().getId();
        cr.setUserId(userId);
        String[] fileUrls = params.getFiles();
        if(fileUrls!=null&&fileUrls.length>0){
            List<RemarkFile> rfList=new ArrayList<>();
            for (String fileUrl : fileUrls) {
                  RemarkFile rf=new RemarkFile();
                  rf.setUrl(fileUrl);
                  rfList.add(rf);
            }
            cr.setFiles(rfList);
        }
        //判断是否是根评论，判断依据是：是否有回复对象，没有则是根评论
        String replyCommentId = params.getReplyCommentId();
        if(replyCommentId==null){
            save(cr); //是空的话那就是根评论，可以直接保存了，其他字段有默认值
            LambdaUpdateWrapper<Course> luwCourse=new LambdaUpdateWrapper<>();
            luwCourse.setSql("remark_count=remark_count+1");
            luwCourse.eq(Course::getId,params.getCourseId());
            courseService.update(luwCourse);
            return Result.success("评论发布成功！");
        }
        //判断这个被回复评论id是否存在
        CourseRemark replyedComment = getById(replyCommentId);
        if(replyedComment ==null) return Result.error("被回复评论不存在！");
        cr.setReplyToCommentId(replyCommentId);
        if(replyedComment.getRootCommentId().equals("0")){
            //如果是0，说明这个被回复的id就是根评论，如果不是0，那这个评论已经被保存过了，因此它已经记录了根评论的id
            cr.setRootCommentId(replyCommentId);
        }else {
            cr.setRootCommentId(replyedComment.getRootCommentId());
        }
        cr.setReplyToUserId(replyedComment.getUserId());
        save(cr);
        //根评论回复数需要+1
        LambdaUpdateWrapper<CourseRemark> luw=new LambdaUpdateWrapper<>();
        luw.setSql("count=count+1");
        luw.eq(CourseRemark::getId,cr.getRootCommentId());
        update(luw);
        //该课程的评论数+1
        LambdaUpdateWrapper<Course> luwCourse=new LambdaUpdateWrapper<>();
        luwCourse.setSql("remark_count=remark_count+1");
        luwCourse.eq(Course::getId,params.getCourseId());
        courseService.update(luwCourse);
        return Result.success("评论发布成功！");

    }

    @Override
    public Result getCourseRootRemark(RootRemarkQuery params) {

        Page<CourseRemark> p=new Page<>(params.getPage(),params.getPageSize());
        String courseId = params.getCourseId();
        LambdaQueryWrapper<CourseRemark> lqw=new LambdaQueryWrapper<>();
        lqw.eq(CourseRemark::getCourseId,courseId);
        lqw.eq(CourseRemark::getRootCommentId,"0");
        lqw.orderByDesc(CourseRemark::getCommentTime);
        Page<CourseRemark> page = this.page(p, lqw);
        long total = page.getTotal();
        PaginationResult<RemarkShow> pr=new PaginationResult<>(List.of(),0L);
        List<CourseRemark> records = page.getRecords();
        if(records==null||records.isEmpty()) return Result.success(pr);
        pr.setTotal(total);
        List<RemarkShow> rsList = getRemarkShows(records);
        pr.setData(rsList);
        return Result.success(pr);
    }

    private List<RemarkShow> getRemarkShows(List<CourseRemark> records) {
        List<RemarkShow> rsList=new ArrayList<>();
        for (CourseRemark record : records) {
            RemarkShow rs = BeanUtil.copyProperties(record, RemarkShow.class,"files");
            String userId = record.getUserId(); //获取用户的信息
            StudentVo studentInfo = userClient.getStudentById(userId);
            rs.setUser(studentInfo);
            List<RemarkFile> files = record.getFiles();
            if(files!=null&&!files.isEmpty()){
                rs.setFiles(files.stream().map(RemarkFile::getUrl).collect(Collectors.toList()));
            }
            String rootCommentId = record.getRootCommentId();
            String replyToCommentId = record.getReplyToCommentId();
            if(!rootCommentId.equals(replyToCommentId)){  //如果相等，则回复的是根评论，不需要查询被回复用户的信息
                String replyToUserId = record.getReplyToUserId();
                StudentVo repliedUser = userClient.getStudentById(replyToUserId);
                rs.setRepliedUser(repliedUser);
            }
            rsList.add(rs);
        }
        return rsList;
    }
    @Override
    public Result getReplyList(GetReplyParams params) {
        PaginationResult<RemarkShow> pr=new PaginationResult<>();
        LambdaQueryWrapper<CourseRemark> lqw=new LambdaQueryWrapper<>();
        lqw.eq(CourseRemark::getCourseId,params.getCourseId());
        lqw.eq(CourseRemark::getRootCommentId,params.getCommentId());
        long total = this.count(lqw); //数据总量
        lqw.orderByAsc(CourseRemark::getCommentTime);
        lqw.last("LIMIT "+params.getIndex()+","+params.getSize());
        List<CourseRemark> replyList = this.list(lqw);
        List<RemarkShow> rsList = getRemarkShows(replyList);
        pr.setTotal(total);
        pr.setData(rsList);
        return Result.success(pr);
    }

    @Override
    public Result getCourseStar(String courseId) {
        BigDecimal score = courseRemarkRepository.getCourseStar(courseId);
        if(score==null) return Result.success();
        return Result.success(score);
    }
}
