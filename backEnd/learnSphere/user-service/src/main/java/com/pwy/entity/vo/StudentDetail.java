package com.pwy.entity.vo;

import lombok.Data;
//学生详情页查询的信息
@Data
public class StudentDetail {

    private String id;

    private String nickname;

    private String avatar;

    private Short gender;

    private String introduction;
}
