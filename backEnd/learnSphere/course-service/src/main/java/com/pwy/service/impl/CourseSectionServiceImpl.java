package com.pwy.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.entity.pojo.CourseSection;
import com.pwy.repository.CourseSectionRepository;
import com.pwy.service.CourseSectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseSectionServiceImpl extends ServiceImpl<CourseSectionRepository, CourseSection> implements CourseSectionService {

    private final CourseSectionRepository courseSectionRepository;
    @Override
    public void batchInsertSection(List<CourseSection> sectionInsertList) {
        courseSectionRepository.batchInsertSection(sectionInsertList);
    }
}
