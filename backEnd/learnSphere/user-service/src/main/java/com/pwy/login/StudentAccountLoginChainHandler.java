package com.pwy.login;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pwy.common.Result;
import com.pwy.entity.dto.UserLoginDto;
import com.pwy.entity.pojo.Admin;
import com.pwy.entity.pojo.Student;
import com.pwy.enums.SystemRoleEnum;
import com.pwy.enums.UserLoginTypeEnum;
import com.pwy.service.StudentService;
import com.pwy.utils.PasswordUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(5)
@RequiredArgsConstructor
public class StudentAccountLoginChainHandler extends UserLoginHandler{

    private final StudentService service;

    @Override
    public Result loginHandler(UserLoginDto dto) {
        UserLoginTypeEnum loginType = dto.getLoginType();
        SystemRoleEnum loginRole = dto.getLoginRole();
        if(loginType.equals(UserLoginTypeEnum.ACCOUNT_LOGIN)&&loginRole.equals(SystemRoleEnum.SYSTEM_STUDENT)){
            String account = dto.getAccount();
            LambdaQueryWrapper<Student> lqw=new LambdaQueryWrapper<>();
            lqw.eq(Student::getPhone,account);
            Student student = service.getOne(lqw);
            if(student==null){
                return Result.error("用户不存在！");
            }
            String password = dto.getPassword();
            if (!PasswordUtils.verifyPassword(password,student.getPassword())) return Result.error("密码错误");
            return Result.success(student.getId(),null);
        }
        return next(dto);
    }
}
