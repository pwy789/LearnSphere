package com.pwy.login;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pwy.common.Result;
import com.pwy.entity.dto.UserLoginDto;
import com.pwy.entity.pojo.Student;
import com.pwy.entity.pojo.Teacher;
import com.pwy.enums.SystemRoleEnum;
import com.pwy.enums.UserLoginTypeEnum;
import com.pwy.service.TeacherService;
import com.pwy.utils.PasswordUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(6)
@RequiredArgsConstructor
public class TeacherAccountLoginChainHandler extends UserLoginHandler{

    private final TeacherService service;


    @Override
    public Result loginHandler(UserLoginDto dto) {
        UserLoginTypeEnum loginType = dto.getLoginType();
        SystemRoleEnum loginRole = dto.getLoginRole();
        if(loginType.equals(UserLoginTypeEnum.ACCOUNT_LOGIN)&&loginRole.equals(SystemRoleEnum.SYSTEM_TEACHER)){
            String account = dto.getAccount();
            LambdaQueryWrapper<Teacher> lqw=new LambdaQueryWrapper<>();
            lqw.eq(Teacher::getPhone,account);
            Teacher teacher = service.getOne(lqw);
            if(teacher==null){
                return Result.error("用户不存在！");
            }
            String password = dto.getPassword();
            if (!PasswordUtils.verifyPassword(password,teacher.getPassword())) return Result.error("密码错误");
            return Result.success(teacher.getId(),null);
        }
        return next(dto);
    }
}
