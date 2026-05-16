package com.pwy.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserLoginTypeEnum {
    ACCOUNT_LOGIN("账号登录","account"),
    QQ_EMAIL_LOGIN("邮箱登录","qqEmail");

    private final String name;
    @JsonValue
    private final String type;


}
