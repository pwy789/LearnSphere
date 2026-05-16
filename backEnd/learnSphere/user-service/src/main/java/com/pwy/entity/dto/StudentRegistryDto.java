package com.pwy.entity.dto;

import lombok.Data;
//学生注册dto
@Data
public class StudentRegistryDto {
    private String phone;

    private String qqEmail;

    private String password;

    private String captcha;
}
