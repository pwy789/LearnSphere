package com.pwy.service;

import cn.hutool.http.server.HttpServerRequest;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.dto.StudentRegistryDto;
import com.pwy.entity.dto.StudentSearch;
import com.pwy.entity.dto.UpdatePasswordForm;
import com.pwy.entity.pojo.Student;
import jakarta.servlet.http.HttpServletRequest;

public interface StudentService extends IService<Student> {
    Result registry(StudentRegistryDto dto);

    Result sendCaptcha(String qqEmail);



    Result getPersonInfo();

    Result updateUserInfo(Student student);

    Result updateUserAvatar(String avatar);

    Result updateUserPassword(UpdatePasswordForm form);

    Result wxBindGetQrCode();


    Result bindWxInfoToAccount();

    Result getDetail(String userId);

    Result getStudentList(PaginationRequest<StudentSearch> request);

    Result updateByAdmin(Student student);

    Result addStudent(Student student);
}
