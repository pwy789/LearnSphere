package com.pwy.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.authorization.LearnSphereAuthorize;
import com.pwy.clients.MediaClient;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.dto.StudentSearch;
import com.pwy.entity.dto.UpdatePasswordForm;
import com.pwy.entity.dto.StudentRegistryDto;
import com.pwy.entity.pojo.Student;
import com.pwy.enums.GenderEnum;
import com.pwy.service.StudentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;



@Slf4j
@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private MediaClient mediaClient;
    //发送qq邮箱验证码
    @GetMapping("/sendCaptcha")
    public Result sendCaptcha(@RequestParam("qqEmail") String qqEmail){
       return studentService.sendCaptcha(qqEmail);
    }
    //注册账号
    @PostMapping("/registry")
    public Result registry(@RequestBody StudentRegistryDto dto){
       return studentService.registry(dto);
    }

    @LearnSphereAuthorize(authorities = "student:info")
    //获取个人信息
    @GetMapping("/info")
    public Result getPersonInfo(){
       return studentService.getPersonInfo();
    }
    @LearnSphereAuthorize(authorities = "student:info:update")
    //修改用户基本信息
    @PutMapping("/update")
    public Result updateUserInfo(@RequestBody Student student){
        String nickname = student.getNickname();
        if(StringUtils.isBlank(nickname)) return Result.error("昵称不能为空!");
        short gender = student.getGender();
        if(gender!= GenderEnum.WOMAN.getCode()&&gender!=GenderEnum.MAN.getCode()) return Result.error("请输入合法的性格枚举!");
        return studentService.updateUserInfo(student);
    }
    //修改头像
    @LearnSphereAuthorize(authorities = "student:avatar:update")
    @PutMapping("/avatar")
    public Result updateUserAvatar(@RequestParam("avatar") String avatar){
        //检查文件是否在服务器存在
        boolean isExist = mediaClient.checkImageExist(avatar);
        if(!isExist) return Result.error("文件不存在!");
        return studentService.updateUserAvatar(avatar);
    }
    @LearnSphereAuthorize(authorities = "student:password:update")
    //修改密码
    @PutMapping("/password")
    public Result updateUserPassword(@RequestBody UpdatePasswordForm form){
        return studentService.updateUserPassword(form);
    }
    //绑定微信,获取二维码
    @GetMapping("/wxBind/getQrCode")
    public Result wxBindGetQrCode(){
        return studentService.wxBindGetQrCode();
    }
    //绑定微信的用户信息到该账户
    @PutMapping("/wxBind/info")
    public Result bindWxInfoToAccount(){
        return studentService.bindWxInfoToAccount();
    }
    //获取个人详情信息
    @GetMapping("/detail")
    public Result getDetail(String userId){
        if(StringUtils.isBlank(userId)) return Result.error("未知用户!");
        return studentService.getDetail(userId);
    }

    @PostMapping("/list")
    public Result list(@RequestBody PaginationRequest<StudentSearch> request){

        return studentService.getStudentList(request);
    }

    @PutMapping("/updateByAdmin")
    public Result updateByAdmin(@RequestBody Student student){
        return studentService.updateByAdmin(student);
    }

    @PostMapping("add")
    public Result addStudent(@RequestBody Student student){
        return studentService.addStudent(student);
    }

}
