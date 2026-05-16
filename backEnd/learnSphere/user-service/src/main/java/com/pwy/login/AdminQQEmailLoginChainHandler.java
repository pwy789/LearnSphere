package com.pwy.login;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pwy.common.Result;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.dto.UserLoginDto;
import com.pwy.entity.pojo.Admin;
import com.pwy.enums.SystemRoleEnum;
import com.pwy.enums.UserLoginTypeEnum;
import com.pwy.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

//管理员qq邮箱登录方式处理执行链
@Component
@Order(2)
@RequiredArgsConstructor
public class AdminQQEmailLoginChainHandler extends UserLoginHandler {

    private final StringRedisTemplate redisTemplate;

    private final AdminService adminService;
    @Override
    public Result loginHandler(UserLoginDto dto) {
        UserLoginTypeEnum loginType = dto.getLoginType();
        SystemRoleEnum loginRole = dto.getLoginRole();
        if(loginType.equals(UserLoginTypeEnum.QQ_EMAIL_LOGIN)&&loginRole.equals(SystemRoleEnum.SYSTEM_ADMIN)){
            //此时邮箱已经在上一个执行链校验完成了,无需再次校验
            String qqEmail = dto.getQqEmail();
            Admin admin = adminService.getOne(new LambdaQueryWrapper<Admin>().eq(Admin::getQqEmail,qqEmail));
            if(admin == null){
                return Result.error("用户不存在！");
            }
            String captcha = dto.getCaptcha();
            String code = redisTemplate.opsForValue().get(RedisConstant.ADMIN_LOGIN_CAPTCHA_KEY_PRE + admin.getId());
            if(code==null) return Result.error("验证码已失效，请重新获取！");
            if(!captcha.equals(code)){
                return Result.error("验证码错误！");
            }
            return Result.success(admin.getId(),null);
        }
        return next(dto);

    }
}
