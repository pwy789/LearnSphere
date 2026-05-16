package com.pwy.enums;

import lombok.Getter;

//课程状态枚举
@Getter
public enum CourseStatusEnum {
    COURSE_DRAFT("草稿",(short) 0),
    COURSE_UNDER_REVIEW("审核中",(short)1),
    COURSE_FAIL("审核未通过",(short)2),
    COURSE_PENDING_PUBLISH("待发布",(short)3),
    COURSE_PUBLISHED("已发布",(short)4);
    private final String name;

    private final short code;

    CourseStatusEnum(String name,short code){
        this.name=name;
        this.code=code;
    }
}
