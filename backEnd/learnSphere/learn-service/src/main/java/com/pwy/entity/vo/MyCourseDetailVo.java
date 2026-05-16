package com.pwy.entity.vo;

import com.pwy.entity.OutlinesTitleVo;
import com.pwy.entity.StudyProgress;
import com.pwy.entity.TeacherVo;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

//我的课程详情页实体类
@Data
public class MyCourseDetailVo {
    private String id;

    private String name;

    private String mainCategoryName;

    private String subCategoryName;

    private String coverUrl;

    private String teacherName;

    private Byte videoProgress; //视频进度,即当前节视频观看进度

    private LocalDateTime lastLearnTime;

    private List<OutlinesTitleVo> outlines;

    private StudyProgress studyProgress;
}
