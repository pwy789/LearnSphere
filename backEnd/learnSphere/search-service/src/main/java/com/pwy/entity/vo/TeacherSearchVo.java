package com.pwy.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//检索出的教师信息,包含教师id,姓名,头像,学校
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeacherSearchVo {

    private String id;

    private String name;

    private String avatar;

    private String school;
}
