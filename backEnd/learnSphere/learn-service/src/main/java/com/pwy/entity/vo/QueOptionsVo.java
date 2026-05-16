package com.pwy.entity.vo;

import lombok.Data;

@Data
public class QueOptionsVo {
    private String id;

    private String queId; //所属题目id

    private String content; //选项内容

    private Integer sortOrder; //选项排序
}
