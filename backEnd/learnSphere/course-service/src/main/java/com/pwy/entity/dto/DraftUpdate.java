package com.pwy.entity.dto;

import com.pwy.entity.pojo.Course;
import com.pwy.entity.pojo.CourseChapter;
import com.pwy.entity.pojo.CourseSection;
import lombok.Data;

import java.util.List;

//修改草稿映射
@Data
public class DraftUpdate {
    // 草稿的基本信息
    private Course courseBaseInfo;
    //章删除操作集合(根据章id删除)
    private List<String> chapterDelOperate;

    private List<String> sectionDelOperate;

    private List<ChapterSectionAddOperate> chapterSectionAddOperate;

    private List<CourseSection> sectionAddOperate;

    private List<CourseChapter> chapterUpdateOperate;

    private List<CourseSection> sectionUpdateOperate;
}
