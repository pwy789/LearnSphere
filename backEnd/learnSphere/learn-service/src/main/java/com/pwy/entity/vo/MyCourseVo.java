package com.pwy.entity.vo;

import com.pwy.entity.StudyProgress;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MyCourseVo {
    private String id;

    private String name;

    private String coverUrl;

    private LocalDateTime startTime;

    private String teacherName;

    private StudyProgress progress;
}
