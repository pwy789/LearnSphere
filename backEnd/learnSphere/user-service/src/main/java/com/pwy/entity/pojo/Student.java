package com.pwy.entity.pojo;

import lombok.Data;

import java.time.LocalDateTime;

//学生实体类
@Data
public class Student {
    private String id;

    private String nickname;

    private String phone;

    private String password;

    private String qqEmail;

    private String openid;

    private String avatar;

    private short gender;

    private String introduction;

    private LocalDateTime registerTime;
}
