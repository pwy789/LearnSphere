package com.pwy.entity.vo;

import com.pwy.entity.TeacherVo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseVo {
    private String id;

    private String name;

    private String subCategoryId;

    private String mainCategoryId;

    private String overview;

    private String preKnowledge;

    private String coverUrl;

    private String reason;

    private BigDecimal price;

    private String startTime;

    private String createTime;

    private String updateTime;

    private Short status;

    private TeacherVo teacherInfo;

    private Integer teacherId;

    private List<CourseOutline> outline;

    private Integer joinNumber;

    private Integer remarkCount;
}
