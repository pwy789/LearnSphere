package com.pwy.entity.other;

import lombok.Data;
//存储所有状态是启用的分类
@Data
public class CategoryEnable {
    //主分类id
    private Integer mainId;
    //主分类名称
    private String mainName;
    //子分类id
    private Integer subId;
    //子分类名称
    private String subName;
}
