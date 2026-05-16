package com.pwy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.common.Result;
import com.pwy.entity.pojo.VideoTeacher;
import com.pwy.entity.vo.VideoItem;
import com.pwy.repository.VideoTeacherRepository;
import com.pwy.service.VideoTeacherService;
import com.pwy.utils.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
@Slf4j
@Service
public class VideoTeacherServiceImpl extends ServiceImpl<VideoTeacherRepository, VideoTeacher> implements VideoTeacherService {


    @Override
    public Result removeSourceById(String id) {
        boolean isSuccess = removeById(id);
        return isSuccess?Result.success("删除成功"):Result.error("删除失败！请稍后重试");
    }

    @Override
    public Result addSource(String fileMd5,String fileName) {
        VideoTeacher videoTeacher=new VideoTeacher();
        videoTeacher.setTeacherId(Integer.valueOf(SecurityContext.getUser().getId()));
        videoTeacher.setVideoId(fileMd5);
        videoTeacher.setFileName(fileName);
        save(videoTeacher);
        return Result.success();
    }

    @Override
    public Result searchVideo(String keyword) {
        LambdaQueryWrapper<VideoTeacher> lqw=new LambdaQueryWrapper<>();
        lqw.eq(VideoTeacher::getTeacherId,Integer.valueOf(SecurityContext.getUser().getId()));
        lqw.like(VideoTeacher::getFileName,keyword);
        lqw.select(VideoTeacher::getVideoId,VideoTeacher::getFileName);
        List<VideoTeacher> result = list(lqw);
        if(result.isEmpty()){
            return Result.success(Collections.emptyList());
        }
        return Result.success(result);
    }

    @Override
    public Result getVideoList() {
        Integer teacherId = Integer.valueOf(SecurityContext.getUser().getId());
         LambdaQueryWrapper<VideoTeacher> lqw=new LambdaQueryWrapper<>();
         lqw.eq(VideoTeacher::getTeacherId,teacherId);
         lqw.select(VideoTeacher::getVideoId,VideoTeacher::getFileName);
        List<VideoTeacher> list = list(lqw);
        if(list.isEmpty()) return Result.success(Collections.emptyList());
        List<VideoItem> result = BeanUtil.copyToList(list, VideoItem.class);
        return Result.success(result);
    }
}
