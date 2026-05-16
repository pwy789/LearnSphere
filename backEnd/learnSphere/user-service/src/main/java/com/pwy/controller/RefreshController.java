
package com.pwy.controller;


import com.pwy.common.Result;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.SystemRole;
import com.pwy.entity.pojo.SysPermission;
import com.pwy.entity.vo.DoubleToken;
import com.pwy.enums.SystemRoleEnum;
import com.pwy.service.SysPermissionService;
import com.pwy.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@RequestMapping("/auth/refresh")
@RestController
public class RefreshController {
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private SysPermissionService sysPermissionService;
    @PostMapping("/teacher")
    public Result refreshTeacherToken(@RequestBody DoubleToken doubleToken){
        return refresh(doubleToken,SystemRoleEnum.SYSTEM_TEACHER);
    }
    @PostMapping("/admin")
    public Result refreshAdminToken(@RequestBody DoubleToken doubleToken){

        return refresh(doubleToken,SystemRoleEnum.SYSTEM_ADMIN);
    }
    @PostMapping("/student")
    public Result refreshStudentToken(@RequestBody DoubleToken doubleToken){

        return refresh(doubleToken,SystemRoleEnum.SYSTEM_STUDENT);
    }

    private Result refresh(DoubleToken doubleToken,SystemRoleEnum roleEnum){
        String refreshKey = null;
        String refreshToken = doubleToken.getRefreshToken();
        switch (roleEnum){
            case SYSTEM_ADMIN -> refreshKey=RedisConstant.REFRESH_TOKEN_ADMIN_KEY_PRE + refreshToken;
            case SYSTEM_TEACHER -> refreshKey=RedisConstant.REFRESH_TOKEN_TEACHER_KEY_PRE+refreshToken;
            case SYSTEM_STUDENT -> refreshKey=RedisConstant.REFRESH_TOKEN_STUDENT_KEY_PRE+refreshToken;
        }

        if(refreshToken==null) return Result.error("无refreshToken,请重新登录!");
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(refreshKey);
        if(entries.isEmpty()){
            //说明用户登录过期了
            return Result.error("身份过期,请重新登陆!");
        }
        Map.Entry<Object, Object> entry = entries.entrySet().iterator().next();
        String TeacherId =(String) entry.getKey();
        if(TeacherId==null){
            //说明用户登录过期了
            return Result.error("身份过期,请重新登陆!");
        }
        String role = (String) entry.getValue();
        if(!Objects.equals(role, roleEnum.getValue())) return Result.error("您没有该权限!");
        //存在,刷新refreshToken的时间
        redisTemplate.expire(refreshKey, RedisConstant.REFRESH_TOKEN_TTL, TimeUnit.MINUTES);
        //生成新的accessToken
        List<SysPermission> permissions =sysPermissionService.getUserPermission(TeacherId,roleEnum);
        SystemRole systemRole=new SystemRole(TeacherId, roleEnum.getValue(),permissions.stream().map(SysPermission::getCode).collect(Collectors.toSet()));
        String newAccessToken = JwtUtils.createToken(systemRole);
        return Result.success(newAccessToken,"");
    }
}

