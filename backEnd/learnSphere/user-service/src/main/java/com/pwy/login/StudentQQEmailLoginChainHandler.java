package com.pwy.login;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pwy.common.Result;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.dto.UserLoginDto;
import com.pwy.entity.pojo.Admin;
import com.pwy.entity.pojo.Student;
import com.pwy.enums.SystemRoleEnum;
import com.pwy.enums.UserLoginTypeEnum;
import com.pwy.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(4)
@RequiredArgsConstructor
public class StudentQQEmailLoginChainHandler extends UserLoginHandler{

    private final StringRedisTemplate redisTemplate;

    private final StudentService service;
    @Override
    public Result loginHandler(UserLoginDto dto) {
        UserLoginTypeEnum loginType = dto.getLoginType();
        SystemRoleEnum loginRole = dto.getLoginRole();
        if(loginType.equals(UserLoginTypeEnum.QQ_EMAIL_LOGIN)&&loginRole.equals(SystemRoleEnum.SYSTEM_STUDENT)){
            String qqEmail = dto.getQqEmail();
            Student student = service.getOne(new LambdaQueryWrapper<Student>().eq(Student::getQqEmail,qqEmail));
            if(student == null){
                return Result.error("用户不存在！");
            }
            String captcha = dto.getCaptcha();
            String code = redisTemplate.opsForValue().get(RedisConstant.STUDENT_CAPTCHA_KEY_PRE + qqEmail);
            if(code==null) return Result.error("验证码已失效，请重新获取！");
            if(!captcha.equals(code)){
                return Result.error("验证码错误！");
            }
            return Result.success(student.getId(),null);
        }
        return next(dto);
    }
}
