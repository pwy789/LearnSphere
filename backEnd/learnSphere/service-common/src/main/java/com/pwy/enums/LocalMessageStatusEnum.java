package com.pwy.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

//本地消息表消息状态
@AllArgsConstructor
@Getter
public enum LocalMessageStatusEnum {

    TO_BE_CONSUMED("待消费",(short)0),

    CONSUMED("已消费",(short)1),

    EXECUTION_FAIL("执行失败",(short)2);
    private final String desc;
    @EnumValue
    private final Short code;
}
