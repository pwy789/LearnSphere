package com.pwy.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pwy.entity.pojo.CourseSection;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseSectionRepository extends BaseMapper<CourseSection> {
    void batchInsertSection(List<CourseSection> sectionInsertList);

}
