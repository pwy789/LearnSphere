package com.pwy.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import com.pwy.common.CustomException;
import lombok.Getter;

//课程类型枚举
@Getter
public enum QuestionTypeEnum {

    SINGLE_CHOICE("单选题","singleChoice",(short)0),
    MULTIPLE_CHOICE("多选题","multipleChoice",(short)1),
    JUDGE("判断题","judge",(short)2),
    FILL("填空题","fill",(short)3),
    SHORT_ANSWER("简答题","shortAnswer",(short)4),
    WORD_PROBLEM("应用题","wordProblem",(short)5);

    private final String name;
    @JsonValue
    @EnumValue
    private final String value;

    private final Short order; //这个order代表这个题型显示的排序，比如0就代表显示在最前面

     QuestionTypeEnum(String name,String value,Short order){
        this.name=name;
        this.value=value;
        this.order=order;
    }

    //判断给定value是否合法
    public static boolean isLegal(String value){
        for (QuestionTypeEnum questionTypeEnum : QuestionTypeEnum.values()) {
            if(questionTypeEnum.getValue().equals(value)) return true;
        }
        return false;
    }

    //判断给定value是否是选择题
    public static boolean isChoice(String value){
         QuestionTypeEnum typeEnum = null;
        for (QuestionTypeEnum questionTypeEnum : QuestionTypeEnum.values()) {
            if(questionTypeEnum.getValue().equals(value)) typeEnum=questionTypeEnum;
        }
        if(typeEnum==null) throw new CustomException("题目类型不正确！");
        return typeEnum.equals(QuestionTypeEnum.SINGLE_CHOICE) || typeEnum.equals(QuestionTypeEnum.MULTIPLE_CHOICE);
    }
    //根据给定的value返回枚举
    public static QuestionTypeEnum getByValue(String value){
        for (QuestionTypeEnum questionTypeEnum : QuestionTypeEnum.values()) {
            if(questionTypeEnum.getValue().equals(value)) return questionTypeEnum;
        }
        return null;
    }

}
