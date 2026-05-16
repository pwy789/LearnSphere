package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.Result;
import com.pwy.entity.pojo.VideoTeacher;

public interface VideoTeacherService extends IService<VideoTeacher> {
    Result removeSourceById(String id);

    Result addSource(String fileMd5,String fileName);

    Result searchVideo(String keyword);

    Result getVideoList();
}
