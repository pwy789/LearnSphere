package com.pwy.entity.other;

import lombok.Data;

@Data
public class ChoiceOptions {

    private String id;

    private String content; //选项

    private Boolean isCorrect; //是否是正确答案
}
