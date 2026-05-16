package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.Result;
import com.pwy.entity.dto.CreateRemark;
import com.pwy.entity.dto.GetReplyParams;
import com.pwy.entity.dto.RootRemarkQuery;
import com.pwy.entity.pojo.CourseRemark;

public interface CourseRemarkService extends IService<CourseRemark> {
    Result createARemark(CreateRemark params);

    Result getCourseRootRemark(RootRemarkQuery params);

    Result getReplyList(GetReplyParams params);

    Result getCourseStar(String courseId);
}
