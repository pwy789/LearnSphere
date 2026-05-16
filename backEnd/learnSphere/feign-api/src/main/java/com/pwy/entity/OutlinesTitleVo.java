package com.pwy.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Data
public class OutlinesTitleVo {

    private String chapterTitle;

    private List<String> sectionTitles;
}
