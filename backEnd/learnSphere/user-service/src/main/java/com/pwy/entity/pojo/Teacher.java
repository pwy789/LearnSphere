package com.pwy.entity.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDate;

@Data
public class Teacher {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String name;

    private String phone;

    private String password;

    private String avatar;

    private String school;

    private String introduction;


    private LocalDate entryTime;
    //性别
    private Short gender;
}
