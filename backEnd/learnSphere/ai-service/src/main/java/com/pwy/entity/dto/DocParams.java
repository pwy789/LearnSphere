package com.pwy.entity.dto;

import lombok.Data;
//查询文档条件
@Data
public class DocParams {

    private String search; //搜索的内容

    private String type; //文档内容

    private String sort; //升序或者降序
}
