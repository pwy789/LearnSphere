package com.pwy.entity;

import com.pwy.common.CustomException;
import lombok.Data;
//排序规则
@Data
public class SortRule {
    private String field;

    private String sort;

    public  void isSortLegal(){
        if(!this.sort.equals("desc")&&!this.sort.equals("asc")){
            throw new CustomException("排序字段不合法！");
        }

    }
}
