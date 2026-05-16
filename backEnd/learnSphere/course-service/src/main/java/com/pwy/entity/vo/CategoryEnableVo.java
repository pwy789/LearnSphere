package com.pwy.entity.vo;

import com.pwy.entity.other.SubItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;


//返回给前端所有状态为启用的分类
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryEnableVo {
    private String mainId;

    private String mainName;
    //子分类项
    private List<SubItem> subs;


}
