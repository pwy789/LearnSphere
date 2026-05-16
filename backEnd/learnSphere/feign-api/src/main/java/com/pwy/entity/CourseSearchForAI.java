package com.pwy.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class CourseSearchForAI {
    private String id;

    private String name;

    private Integer joinNumber;

    private String overview;

    private String teacherName;

    private BigDecimal price;

    private String startTime;
}
