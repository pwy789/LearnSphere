package com.pwy.controller;

import cn.hutool.core.lang.UUID;
import com.pwy.common.Result;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.SystemRole;
import com.pwy.entity.dto.UserLoginDto;
import com.pwy.entity.pojo.SysPermission;
import com.pwy.entity.vo.DoubleToken;
import com.pwy.login.UserLoginHandler;
import com.pwy.service.SysPermissionService;
import com.pwy.utils.JwtUtils;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

//用户基础方式登录（账号登录、邮箱登录）
@RestController
@RequestMapping("/login")
public class UserLoginController {
    //必须按照名称去查找Bean，否则会报错找到多个Bean
    @Resource
    private UserLoginHandler userLoginHandler;

    @Resource
    private SysPermissionService sysPermissionService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @PostMapping
    public Result post(@RequestBody UserLoginDto dto) {
        Result response = userLoginHandler.loginHandler(dto);
        if(response.getCode() == 200){
            String userId =String.valueOf(response.getData());
            SystemRole sr=new SystemRole();
            sr.setId(userId);
            sr.setRole(dto.getLoginRole().getValue());
            //获取该用户的权限
            List<SysPermission> permissions =sysPermissionService.getUserPermission(userId, dto.getLoginRole());
            sr.setAuthorities(permissions.stream().map(SysPermission::getCode).collect(Collectors.toSet()));
            String accessToken = JwtUtils.createToken(sr);
            String refreshToken = UUID.randomUUID().toString(true);
            //将refreshToken存入redis
            String key=null;
            switch (dto.getLoginRole()) {
                case SYSTEM_ADMIN -> key=RedisConstant.REFRESH_TOKEN_ADMIN_KEY_PRE;
                case SYSTEM_STUDENT ->  key=RedisConstant.REFRESH_TOKEN_STUDENT_KEY_PRE;
                case SYSTEM_TEACHER ->   key=RedisConstant.REFRESH_TOKEN_TEACHER_KEY_PRE;
            }
            stringRedisTemplate.opsForHash().put(key+refreshToken,userId,dto.getLoginRole().getValue());
            stringRedisTemplate.expire(key+refreshToken,RedisConstant.REFRESH_TOKEN_TTL, TimeUnit.MINUTES);
            DoubleToken doubleToken=new DoubleToken(accessToken,refreshToken);
            return Result.success(doubleToken,"登录成功");
        }
        return response;
    }
}
