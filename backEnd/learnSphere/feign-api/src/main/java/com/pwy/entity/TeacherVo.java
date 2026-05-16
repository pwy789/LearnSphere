package com.pwy.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TeacherVo {
    private Integer id;

    private String name;

    private String phone;

    private String avatar;

    private String school;

    private String introduction;

    private LocalDate entryTime;
    //性别
    private Short gender;


}
