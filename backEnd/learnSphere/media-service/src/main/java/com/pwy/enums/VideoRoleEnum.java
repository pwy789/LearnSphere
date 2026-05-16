package com.pwy.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
//不同的角色得到不同的实现类
@Getter
@AllArgsConstructor
public enum VideoRoleEnum {

    STUDENT("student","studentGet"),
    TEACGER("teacher","teacherGet"),
    ADMIN("admin","adminGet");

    private final String role;

    private final String implName;
}
