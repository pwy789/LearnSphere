package com.pwy.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.entity.pojo.ExamAnswers;

import com.pwy.repository.ExamAnswersRepository;
import com.pwy.service.ExamAnswersService;
import org.springframework.stereotype.Service;

@Service
public class ExamAnswersServiceImpl extends ServiceImpl<ExamAnswersRepository, ExamAnswers> implements ExamAnswersService {

}
