package com.pwy.common;

import lombok.Data;

@Data
public class PaginationRequest<T> {
    private Integer page;

    private Integer pageSize;

    private T condition;

    public void check(){
        if(this.page==null) throw new CustomException("请给定页码！");

        if(this.pageSize==null) throw new CustomException("请给定页大小！");
        if(this.page<1||this.pageSize<=0){
            throw new CustomException("请给定合理的分页参数！");
        }
    }
}
