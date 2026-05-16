package com.pwy.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.entity.pojo.CourseChapter;
import com.pwy.repository.CourseChapterRepository;
import com.pwy.service.CourseChapterService;
import org.springframework.stereotype.Service;

@Service
public class CourseChapterServiceImpl extends ServiceImpl<CourseChapterRepository, CourseChapter> implements CourseChapterService {
}
