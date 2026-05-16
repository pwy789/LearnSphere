package com.pwy.entity.vo;

import com.pwy.entity.StudentVo;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

//展示评论时需要的数据
@Data
public class RemarkShow {

    private String id;

    private StudentVo user; //评论用户

    private StudentVo repliedUser; //被回复的用户信息

    private String content;

    private List<String> files;

    private String commentTime;

    private Integer count; //根评论下的子级评论数

    private BigDecimal star;
}
