package com.pwy.entity.vo;

import com.pwy.entity.pojo.QueBase;
import lombok.Data;

import java.util.Map;

@Data
public class GetQues {

    private QueBase queBase; //题目的基础信息

    private Integer sortOrder; //题目的排序

    private Map<String,Object> metadata; //题目的其他信息
}
