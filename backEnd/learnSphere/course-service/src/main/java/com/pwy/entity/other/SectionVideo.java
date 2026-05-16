package com.pwy.entity.other;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//课程节、视频映射
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SectionVideo {
    private String sectionId;

    private String sectionTitle;

    private String videoId;



    private String videoName;
}
