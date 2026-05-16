package com.pwy.login;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.common.Result;
import com.pwy.entity.dto.UserLoginDto;
import com.pwy.enums.SystemRoleEnum;
import com.pwy.enums.UserLoginTypeEnum;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

//登录参数校验处理执行链
@Component
@Order(1)
public class LoginParamsCheckChainHandler extends UserLoginHandler {
    @Override
    public Result loginHandler(UserLoginDto dto) {
        UserLoginTypeEnum loginType = dto.getLoginType();

        switch (loginType){
            //账号登录(JDK17箭头->形式的switch不需要手写break)
            case ACCOUNT_LOGIN -> {
                String account = dto.getAccount();
                SystemRoleEnum loginRole = dto.getLoginRole(); //登录角色
                switch (loginRole){
                    case SYSTEM_STUDENT:
                    case SYSTEM_TEACHER:{
                        //当前账户格式必须是手机号
                        String phoneRegex = "^1[3-9]\\d{9}$";
                        if(!account.matches(phoneRegex)){
                            return Result.error("请输入正确的手机号！");
                        }
                        break;
                    }
                    case SYSTEM_ADMIN:{
                        String accountRegex = "^(?![0-9]+$)(?![a-zA-Z]+$)(?![^0-9a-zA-Z]+$)[0-9a-zA-Z\\S]{6,20}$";
                        if(!account.matches(accountRegex)){
                            return Result.error("请输入格式正确的账号,6-20位,必须是数字、字母、符号至少两种组合！");
                        }
                        break;
                    }
                }
                String password = dto.getPassword();
                if(StringUtils.isBlank(password)){
                    return Result.error("请输入密码！");
                }
            }
            //邮箱登录
            case QQ_EMAIL_LOGIN -> {
                   String qqEmail = dto.getQqEmail();
                   String qqEmailRegex="^[1-9]\\d{4,10}@qq\\.com$";
                   if(!qqEmail.matches(qqEmailRegex)){
                       return Result.error("请输入正确的邮箱！");
                   }
                String captcha = dto.getCaptcha(); //验证码
                if(StringUtils.isBlank(captcha)){
                    return Result.error("验证码不能为空！");
                }
            }
        }
         //校验通过，交给下游执行链进行登录处理
        return next(dto);
    }

}
