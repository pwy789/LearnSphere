package com.pwy.entity;

import lombok.Data;
//学习进度
@Data
public class StudyProgress {
    private String curChapterTitle; //当前看到的章标题

    private String curSectionTitle; //当前看到的节标题

    private Integer sectionTotal; //总共的节数

    private Integer curViewSection; //当前观看到第几节
}
