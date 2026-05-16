package com.pwy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.clients.CourseClient;
import com.pwy.common.PaginationRequest;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.entity.CourseForTeacherPublish;
import com.pwy.entity.TeacherVo;
import com.pwy.entity.dto.TeacherSearch;
import com.pwy.entity.pojo.Teacher;
import com.pwy.entity.vo.TeacherHot;
import com.pwy.enums.GenderEnum;
import com.pwy.repository.TeacherRepository;
import com.pwy.service.TeacherService;
import com.pwy.utils.PasswordUtils;
import com.pwy.utils.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
public class TeacherServiceImpl extends ServiceImpl<TeacherRepository, Teacher> implements TeacherService {

    @Autowired
    private CourseClient courseClient;


    @Override
    public Result getPersonInfo() {
        String userId = SecurityContext.getUser().getId();
        Teacher teacher = getById(userId);
        TeacherHot teacherHot = BeanUtil.copyProperties(teacher, TeacherHot.class);
        return Result.success(teacherHot);
    }

    @Override
    public Result getTeacherList(PaginationRequest<TeacherSearch> request) {
        Page<Teacher> pageInfo=new Page<>(request.getPage(),request.getPageSize());
        LambdaQueryWrapper<Teacher> lqw=new LambdaQueryWrapper<>();
        TeacherSearch condition = request.getCondition();
        if(condition!=null){
            String teacherName = condition.getTeacherName();
            String school = condition.getSchool();

            lqw.like(StringUtils.isNotBlank(teacherName),Teacher::getName,teacherName);
            lqw.like(StringUtils.isNotBlank(school),Teacher::getSchool,school);
        }
        Page<Teacher> page = page(pageInfo, lqw);
        PaginationResult<TeacherVo> result=new PaginationResult<>();
        long total = page.getTotal();
        List<Teacher> records = page.getRecords();
        if(records==null||records.isEmpty()){
            result.setTotal(0L);
            result.setData(Collections.emptyList());
            return Result.success(result);
        }
        List<TeacherVo> teacherVos = BeanUtil.copyToList(records, TeacherVo.class);
        result.setTotal(total);
        result.setData(teacherVos);
        return  Result.success(result);

    }

    @Override
    public Result UpdateTeacherInfo(Teacher teacher) {
        //禁止修改密码
        String password = teacher.getPassword();
        if(password != null) return Result.error("禁止修改密码!");
        Result baseInfoCheck = validateTeacherInfo(teacher);
        if(baseInfoCheck.getCode()<200||baseInfoCheck.getCode()>=300) return Result.error(baseInfoCheck.getMessage());
        //检查账号是否重复
        LambdaQueryWrapper<Teacher> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Teacher::getPhone,teacher.getPhone());
        Teacher isPhoneExist = getOne(lqw);
        if(isPhoneExist!=null&&!isPhoneExist.getId().equals(teacher.getId())){
            return Result.error("账号已经存在，请重新设定！");
        }
        //执行更新操作
       return updateById(teacher)?Result.success("修改成功!"):Result.error("修改失败，请稍后重试!");
    }
    //校验老师基本信息
    private Result validateTeacherInfo(Teacher teacher) {
        Short gender = teacher.getGender();
        if(!Objects.equals(gender, GenderEnum.MAN.getCode()) && !Objects.equals(gender, GenderEnum.WOMAN.getCode())){
            return Result.error("教师性别状态非法");
        }
        String name = teacher.getName();
        if(StringUtils.isBlank(name)) return Result.error("教师姓名不能为空");
        String phoneRegex="^1[3-9]\\d{9}$";
        String phone = teacher.getPhone();
        if(!phone.matches(phoneRegex)) return Result.error("手机号格式非法");
        String introduction = teacher.getIntroduction();
        if(StringUtils.isBlank(introduction)) return Result.error("入职时间不能为空");
        String school = teacher.getSchool();
        if(StringUtils.isBlank(school)) return Result.error("毕业院校不能为空");
        LocalDate entryTime = teacher.getEntryTime();
        if(entryTime==null) return Result.error("入职时间不能为空");
        return Result.success();
    }

    @Override
    public Result addTeacher(Teacher teacher) {
        //基本信息校验
        Result baseInfoCheck = validateTeacherInfo(teacher);
        if(baseInfoCheck.getCode()<200||baseInfoCheck.getCode()>=300) return Result.error(baseInfoCheck.getMessage());

        Integer id = teacher.getId();
        if(id!=null) return Result.error("禁止自定义id"); //防止被恶意定义id
        //手机号校验,一个手机号只能绑定一个教师
        String phone = teacher.getPhone();
        LambdaQueryWrapper<Teacher> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Teacher::getPhone,phone);
        lqw.last("LIMIT 1");
        Teacher isExist = getOne(lqw);
        if(isExist!=null) return Result.error("该手机号已经绑定过了");
        //对密码加密
        String password = teacher.getPassword();
        String saltedPassword = PasswordUtils.getHashSaltedPassword(password);
        teacher.setPassword(saltedPassword);
       return save(teacher)?Result.success("添加成功"):Result.error("添加失败，请稍后重试");

    }

    @Override
    public Result getHotTeacher() {
        LambdaQueryWrapper<Teacher> lqw=new LambdaQueryWrapper<>();
        lqw.last("LIMIT 5");
        List<Teacher> teachers = this.list(lqw);
        if(teachers==null||teachers.isEmpty()) return Result.success(Collections.emptyList());
        return Result.success(BeanUtil.copyToList(teachers, TeacherHot.class));
    }

    @Override
    public Result getTeacherDetail(String id) {
        Teacher teacher = this.getById(id);
        if(teacher==null) return Result.error("没有找到该教师！");
        TeacherHot teacherBaseInfo = BeanUtil.copyProperties(teacher, TeacherHot.class);
        List<CourseForTeacherPublish> teacherPublishCourse = courseClient.getTeacherPublishCourse(id);
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("teacher",teacherBaseInfo);
        resultMap.put("courses",teacherPublishCourse);
        //获取这个教师所发布的课程
        return Result.success(resultMap);
    }



}
