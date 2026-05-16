package com.pwy.entity.dto;

import lombok.Data;

import java.util.List;

//章节新增操作集合
@Data
public class ChapterSectionAddOperate {
    private String title;

    private Integer sort;

    private List<SectionBySort> sections;
}
