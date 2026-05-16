package com.pwy.entity.dto;

import lombok.Data;

import java.math.BigDecimal;

//创建一条评论的时候前端需要传的参数
@Data
public class CreateRemark {

    private String courseId; //课程评论

    private String content; //评论的文本内容

    private String[] files; //评论的文件url集合

    private BigDecimal star; //评论星级


    private String replyCommentId; //被回复评论的id
}
