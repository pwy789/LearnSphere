package com.pwy.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum SystemRoleEnum {

    SYSTEM_STUDENT("学生","student"),

    SYSTEM_TEACHER("教师","teacher"),

    SYSTEM_ADMIN("管理员","admin");

    private final String role;
    @JsonValue
    private final String value;


    SystemRoleEnum(String role,String value){
        this.role=role;
        this.value=value;

    }
  public static  SystemRoleEnum fromValue(String role){
      for (SystemRoleEnum value : values()) {
          if(value.getValue().equals(role)) return value;
      }
      throw  new RuntimeException("未知的角色："+role);
  }
}
