package com.pwy.login;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pwy.common.Result;
import com.pwy.entity.dto.UserLoginDto;
import com.pwy.entity.pojo.Admin;
import com.pwy.enums.SystemRoleEnum;
import com.pwy.enums.UserLoginTypeEnum;
import com.pwy.service.AdminService;
import com.pwy.utils.PasswordUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;



@Component
@Order(3)
@RequiredArgsConstructor
public class AdminAccountLoginChainHandler extends UserLoginHandler{

    private final AdminService service;
    @Override
    public Result loginHandler(UserLoginDto dto) {
        UserLoginTypeEnum loginType = dto.getLoginType();
        SystemRoleEnum loginRole = dto.getLoginRole();
        if(loginType.equals(UserLoginTypeEnum.ACCOUNT_LOGIN)&&loginRole.equals(SystemRoleEnum.SYSTEM_ADMIN)){
            String account = dto.getAccount();
            LambdaQueryWrapper<Admin> lqw=new LambdaQueryWrapper<>();
            lqw.eq(Admin::getAccount,account);
            Admin admin = service.getOne(lqw);
            if(admin==null){
                return Result.error("用户不存在！");
            }
            String password = dto.getPassword();
            if (!PasswordUtils.verifyPassword(password,admin.getPassword())) return Result.error("密码错误");
            return Result.success(admin.getId(),null);
        }
        return next(dto);
    }
}
