package com.pwy.mediaGet.impl;

import com.pwy.clients.CourseClient;
import com.pwy.mediaGet.VideoGetTemplate;
import com.pwy.utils.SecurityContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component(value = "teacherGet")
public class TeacherGet extends VideoGetTemplate {

    @Autowired
    private CourseClient courseClient;


    @Override
    protected boolean verify(String sectionId) {
        String teacherId = SecurityContext.getUser().getId();
        String videoId = courseClient.VideoRightForTeacher(sectionId, teacherId);
        return videoId != null;
    }

}
