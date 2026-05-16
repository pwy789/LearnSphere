package com.pwy.enums;

import lombok.Getter;

@Getter
public enum CourseChargeEnum {
     COURSE_FREE("免费",(short) 0),
     COURSE_CHARGE("收费",(short) 1);
    private final String name;

    private final short code;
    CourseChargeEnum(String name, short code){
        this.name=name;
        this.code=code;
    }
}
