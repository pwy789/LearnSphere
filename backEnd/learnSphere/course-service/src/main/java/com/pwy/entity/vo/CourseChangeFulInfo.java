package com.pwy.entity.vo;

import lombok.Data;
//课程高频变动的信息
@Data
public class CourseChangeFulInfo {

    private Integer joinNumber; //参与人数

    private String remarkCount; //评论人数
}
