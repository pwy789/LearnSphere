package com.pwy.mediaGet.impl;

import com.pwy.clients.CourseClient;
import com.pwy.clients.LearnClient;
import com.pwy.mediaGet.VideoGetTemplate;
import com.pwy.utils.SecurityContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component(value = "studentGet")
public class StudentGet extends VideoGetTemplate {


    @Autowired
    private CourseClient courseClient;


    @Autowired
    private LearnClient learnClient;

    @Override
    protected boolean verify(String sectionId) {
        //只有学生购买的课程中包含该节才能获取视频资源
        String courseId = courseClient.getCourseIdBySectionId(sectionId);
        String studentId = SecurityContext.getUser().getId();
        return learnClient.isHaveCourse(studentId, courseId);
    }
}
