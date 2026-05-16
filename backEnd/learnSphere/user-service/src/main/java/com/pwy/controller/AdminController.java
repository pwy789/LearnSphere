package com.pwy.controller;

import cn.hutool.captcha.CaptchaUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pwy.authorization.LearnSphereAuthorize;
import com.pwy.common.Result;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.pojo.Admin;
import com.pwy.service.AdminService;
import com.pwy.service.EmailAsyncService;
import jakarta.mail.MessagingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

@RequestMapping("/admin")
@RestController
@Slf4j
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private EmailAsyncService emailAsyncService;

    @LearnSphereAuthorize(authorities = "teacher:searchByName")
    @GetMapping("/teacher/searchByName")
    public Result searchTeacherByName(String name){
        return adminService.searchTeacherByName(name);
    }

    @GetMapping("/sendCaptcha")
    public Result sendCaptcha(String qqEmail) throws MessagingException {
        //查询这个邮箱是否在数据库中存在
        LambdaQueryWrapper<Admin> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Admin::getQqEmail,qqEmail);
        Admin admin = adminService.getOne(lqw);
        if(admin==null) return Result.error("用户不存在");
        //生成验证码
        String code = CaptchaUtil.createLineCaptcha(200, 100, 6, 10).getCode();
        //将验证码存入redis,有效期为5分钟
        redisTemplate.opsForValue().set(RedisConstant.ADMIN_LOGIN_CAPTCHA_KEY_PRE+admin.getId(),code, RedisConstant.ADMIN_LOGIN_CAPTCHA_TTL, TimeUnit.MINUTES);
        //异步发送邮箱
        emailAsyncService.sendMessageAsync(qqEmail,admin.getName(),code);
        return Result.success("验证码已发送至邮箱,请稍等片刻");
    }
}
