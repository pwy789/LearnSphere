package com.pwy.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Objects;

//课程状态枚举
@Getter
public enum ExamStatusEnum {

    UNDER_REVIEW("审核中",(short) 0),
    UN_PASSED("审核未通过",(short)1),
    PENDING_PUBLISH("待发布",(short)2),
    NOT_START("未开始",(short)3),
    IN_PROGRESS("进行中",(short)4),
    TERMINATE("已结束",(short)5);

    private final String name;
    @EnumValue
    @JsonValue
    private final Short code;



    ExamStatusEnum(String name,Short code){
        this.name=name;
        this.code=code;

    }
    //根据传来的值判断是否合法
    public static boolean isStatusLegal(Short code){
        for (ExamStatusEnum value : ExamStatusEnum.values()) {
            if(Objects.equals(value.getCode(), code)) return true;
        }
        return false;
    }
}
