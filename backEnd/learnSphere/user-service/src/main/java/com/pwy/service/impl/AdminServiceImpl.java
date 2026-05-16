package com.pwy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.common.Result;
import com.pwy.entity.pojo.Admin;
import com.pwy.entity.pojo.Teacher;
import com.pwy.entity.vo.TeacherInfo;
import com.pwy.repository.AdminRepository;
import com.pwy.service.AdminService;
import com.pwy.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;


@Service
public class AdminServiceImpl extends ServiceImpl<AdminRepository, Admin> implements AdminService {

    @Autowired
    private TeacherService teacherService;


    @Override
    public Result searchTeacherByName(String name) {
        if(name==null|| name.equals("")) return Result.success(Collections.emptyList());
        LambdaQueryWrapper<Teacher> lqw=new LambdaQueryWrapper<>();
        lqw.like(Teacher::getName,name);
        lqw.select(Teacher::getId,Teacher::getName);
        List<Teacher> teachers = teacherService.list(lqw);
        if(teachers.isEmpty()) return Result.success(Collections.emptyList());
        List<TeacherInfo> result = BeanUtil.copyToList(teachers, TeacherInfo.class);
        return Result.success(result);
    }
}
