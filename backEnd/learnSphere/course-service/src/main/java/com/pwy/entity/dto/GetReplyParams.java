package com.pwy.entity.dto;

import lombok.Data;
//获取根评论下的回复
@Data
public class GetReplyParams {

    private String courseId; //课程id

    private String commentId; //根评论id

    private Integer index; //分页查询起始索引

    private Integer size; //获取多少条回复
}
