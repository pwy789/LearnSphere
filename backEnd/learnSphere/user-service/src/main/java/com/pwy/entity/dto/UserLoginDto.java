package com.pwy.entity.dto;

import com.pwy.enums.SystemRoleEnum;
import com.pwy.enums.UserLoginTypeEnum;
import lombok.Data;
//用户常规方式登录dto(账号登录、邮箱登录)
@Data
public class UserLoginDto {
    //账号
    private String account;
    //密码
    private String password;
    //邮箱
    private String qqEmail;
    //验证码
    private String captcha;
    //登录方式
    private UserLoginTypeEnum loginType;
    //登录角色
    private SystemRoleEnum loginRole;
}
