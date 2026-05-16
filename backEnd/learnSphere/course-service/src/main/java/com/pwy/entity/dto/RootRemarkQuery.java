package com.pwy.entity.dto;

import lombok.Data;
//分页查询根评论
@Data
public class RootRemarkQuery {

    private Integer page;

    private Integer pageSize;

    private String courseId;
}
