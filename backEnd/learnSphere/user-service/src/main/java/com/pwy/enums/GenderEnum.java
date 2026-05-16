package com.pwy.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum GenderEnum {

    MAN("男",(short)0),
    WOMAN("女",(short)1 );

    private final String gender;

    private final Short code;
}
