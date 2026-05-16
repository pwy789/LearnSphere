package com.pwy.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
//课程阶段枚举
@AllArgsConstructor
@Getter
public enum CourseStageEnum {

    ALL("全部","0"),
    IN_PROGRESS("进行中","1"),
    COMING("即将开始","2");


    private String name;

    private String code;

  public  static boolean checkStageLegal(String code){
      CourseStageEnum[] values = CourseStageEnum.values();
      for (CourseStageEnum value : values) {
          if(code.equals(value.getCode())) return true;
      }
      return false;
  }

  public static  CourseStageEnum getEnum(String code){
      CourseStageEnum[] values = CourseStageEnum.values();
      for (CourseStageEnum value : values) {
          if(code.equals(value.getCode())) return  value;
      }
      return null;
  }
}
