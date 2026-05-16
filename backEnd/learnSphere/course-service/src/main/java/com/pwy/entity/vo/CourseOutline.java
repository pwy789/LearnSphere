package com.pwy.entity.vo;

import com.pwy.entity.other.SectionVideo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

//返回课程大纲数据
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseOutline {
    private String chapterId;

    private String chapterTitle;



    private List<SectionVideo> sections;
}
