package com.pwy.enums;

import lombok.AllArgsConstructor;


//权限校验类型枚举

@AllArgsConstructor
public enum AuthorizeTypeEnum {

    ALL, //需要拥有全部权限资源(默认)
    ANY, //拥有任意一个权限资源即可
    NONE //不包含任意一个权限资源


}
