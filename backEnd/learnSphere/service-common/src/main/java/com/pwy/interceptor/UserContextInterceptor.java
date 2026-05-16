package com.pwy.interceptor;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.common.CustomException;
import com.pwy.common.Result;
import com.pwy.entity.SystemRole;
import com.pwy.utils.JwtUtils;
import com.pwy.utils.SecurityContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.io.PrintWriter;

public class UserContextInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        String token = request.getHeader("token");
        //有token，则说明当前请求需要登录才能访问
        if(StringUtils.isNotBlank(token)){
             if(!JwtUtils.verify(token)){
                 response.setContentType("application/json;charset=UTF-8");
                 response.setCharacterEncoding("UTF-8");
                 response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401
                 PrintWriter writer = response.getWriter();
                 // 2. 返回标准JSON格式
                 writer.write(JSONUtil.toJsonStr( Result.error(401,"token无效或已过期，请重新登录！")));
                 writer.flush();
                 writer.close();
                 return false;
             }
            SystemRole userInfo = JwtUtils.getUserInfo(token);
            SecurityContext.setUser(userInfo);
        }
        //无token，该接口无需登录即可访问
        return true;

    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        SecurityContext.clear();    }
}
