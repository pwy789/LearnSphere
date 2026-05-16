package com.pwy.authorization;

import com.pwy.common.CustomException;
import com.pwy.entity.SystemRole;
import com.pwy.enums.AuthorizeTypeEnum;
import com.pwy.utils.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;

@Slf4j
@Component
@Aspect
public class AuthorizationAspect {

    //权限校验
    @Before(value = "@annotation(LearnSphereAuthorize)")
    public void authorization(JoinPoint joinPoint, LearnSphereAuthorize LearnSphereAuthorize) {

        AuthorizeTypeEnum authorizeType = LearnSphereAuthorize.authorizeType(); //当前接口的权限校验类型
        SystemRole systemRole = SecurityContext.getUser();
        if (systemRole == null) {
            throw new CustomException("请先登录！", 401);
        }
        String[] needAuthorities = LearnSphereAuthorize.authorities(); //当前接口需要的权限资源
        if(needAuthorities == null || needAuthorities.length == 0){
            return;
        }
        Set<String> userAuthorities = systemRole.getAuthorities(); //用户拥有的权限资源
        String userId = systemRole.getId(); //当前用户ID
        String role = systemRole.getRole(); //当前用户角色
        String methodName = joinPoint.getSignature().getName();
        boolean enableAccess = true; //是否可以访问
        switch (authorizeType) {
            case ALL -> {
                if (!userAuthorities.containsAll(Arrays.asList(needAuthorities))) {
                    enableAccess = false;
                }
            }
            case ANY -> {
                boolean isContain = false;
                for (String authority : needAuthorities) {
                    if (userAuthorities.contains(authority)) {
                        isContain = true;
                        break;
                    }
                }
                enableAccess = isContain;
            }
            case NONE -> {
                for (String authority : needAuthorities) {
                    if (userAuthorities.contains(authority)) {
                        enableAccess = false;
                        break;
                    }
                }
            }
        }
        if (!enableAccess) {
            log.info("用户：{} 角色：{} 无权访问接口：{}",userId,role,methodName);
            throw new CustomException("您无权访问该资源！", 403);
        }

    }
}
