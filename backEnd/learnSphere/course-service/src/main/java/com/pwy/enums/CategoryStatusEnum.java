package com.pwy.enums;

import lombok.Getter;

@Getter
public enum CategoryStatusEnum {
    CATEGORY_DISABLED("禁用",(short)0),
    CATEGORY_ENABLE("启用",(short)1);
    private final String name;

    private final short code;

      CategoryStatusEnum(String name, short code){
        this.name=name;
        this.code=code;
    }
}
