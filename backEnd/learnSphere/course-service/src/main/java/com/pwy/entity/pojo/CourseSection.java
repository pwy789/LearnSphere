package com.pwy.entity.pojo;

import lombok.Data;
import lombok.NoArgsConstructor;

//课程节
@Data
@NoArgsConstructor
public class CourseSection {
    private String id;

    private String title;
    //关联的章id
    private String chapterId;

    private Integer sort;
    //关联的视频资源urL
    private String videoId;

    private String videoName;

    public CourseSection(String title, String chapterId, Integer sort, String videoId,String videoName) {
        this.title = title;
        this.chapterId = chapterId;
        this.sort = sort;
        this.videoId = videoId;
        this.videoName=videoName;
    }
}
