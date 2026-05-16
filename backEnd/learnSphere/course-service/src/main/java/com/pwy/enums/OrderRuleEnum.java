package com.pwy.enums;

import lombok.Getter;
//排序
@Getter
public enum OrderRuleEnum {

    FIELD_ASC("升序","asc"),

    FIELD_DESC("降序","desc");

    private String field;

    private String sort;

    OrderRuleEnum(String field,String sort){
        this.field=field;
        this.sort=sort;
    }
}
