package com.pwy.entity.vo;

import lombok.Data;

@Data
public class MyCourseStudyProgress {

    private String curChapterId;

    private String curSectionId;

    private Byte progress;
}
