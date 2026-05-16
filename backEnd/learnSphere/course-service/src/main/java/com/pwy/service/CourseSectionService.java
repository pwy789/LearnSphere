package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.entity.pojo.CourseSection;

import java.util.List;

public interface  CourseSectionService extends IService<CourseSection> {
    void batchInsertSection(List<CourseSection> sectionInsertList);
}
