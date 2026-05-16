package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.Result;
import com.pwy.entity.OutlinesTitleVo;
import com.pwy.entity.dto.*;
import com.pwy.entity.pojo.Course;

import java.util.List;

public interface CourseService extends IService<Course> {
    Result saveCourseToDraft(CourseSave courseSave);

    void saveCourse(CourseSave courseSave);

    Result SearchDraftList(DraftSearchCondition condition);

    Result getOutline(String id);

    Result updateDraft(DraftUpdate draftUpdate);

    Result delDraft(String id);

    boolean removeVideoById(String videoId, List<String> courseIds);

    Result searchCourseByCondition(CourseSearch condition);

    Result updateCourseToDraft(String id);

    Result updateDraftToUnderReview(String id);

    Result searchCourseForAdmin(SearchCondition searchCondition);

    Result getCourseById(String id);

    Result unPassed(String id, String reason);

    Result pass(String id);

    Result stopSale(String id);

    Result publishCourse(String id);

    Result getCourseDetail(String courseId);

    List<OutlinesTitleVo> getOutlinesTitleVos(String courseId);

    Result getFineCourse();

    Result getPublishedCourse();

    Result getCourseByLikeQuery(String name);

    Result getCourseListBySubId(String subId);
}
