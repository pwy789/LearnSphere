package com.pwy.entity.dto;

import com.pwy.entity.other.Outline;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CourseSave {

    private String name;

    private Integer subCategoryId;

    private String overview;

    private String preKnowledge;

    private String coverUrl;


    private BigDecimal price;

    private LocalDateTime startTime;

    private List<Outline> outline;
 }
