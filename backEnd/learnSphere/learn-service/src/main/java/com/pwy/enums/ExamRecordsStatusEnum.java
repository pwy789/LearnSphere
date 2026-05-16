package com.pwy.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;
//考试记录状态枚举
@AllArgsConstructor
@Getter
public enum ExamRecordsStatusEnum {
    IN_PROGRESS("进行中",(short) 0),

    UNDER_REVIEW("批阅中",(short) 1),

    COMPLETED("已完成",(short)2);


    private final String name;
    @EnumValue
    @JsonValue
    private final Short code;
    //根据code判断是否合法
    public static boolean legal(Short code){
        for (ExamRecordsStatusEnum item : ExamRecordsStatusEnum.values()) {
            if(item.getCode().equals(code)) return true;
        }
        return  false;
    }
}
