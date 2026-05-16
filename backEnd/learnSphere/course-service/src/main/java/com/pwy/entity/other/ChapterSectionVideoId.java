package com.pwy.entity.other;

import lombok.Data;
//章、节、视频id映射表
@Data
public class ChapterSectionVideoId {
    private String chapterId;

    private String chapterTitle;

    private String sectionId;


    private String sectionTitle;

    private String videoId;

    private String videoName;
}
