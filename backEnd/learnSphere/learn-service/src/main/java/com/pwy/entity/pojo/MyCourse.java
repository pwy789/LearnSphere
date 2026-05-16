package com.pwy.entity.pojo;

import lombok.Data;

import java.time.LocalDateTime;


@Data
public class MyCourse {
    private String id;

    private String studentId;

    private String courseId;

    private String curChapterId;

    private String curSectionId;

    private Byte progress;

    private LocalDateTime storageTime; //入库时间

    private LocalDateTime lastLearnTime;



}
