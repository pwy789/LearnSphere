package com.pwy.entity.dto;

import lombok.Data;

import java.time.LocalDate;
@Data
public class OrderQueryAdminDto {

    private String status;

    private String subCategoryId;

    private String courseId;

    private LocalDate startTime;

    private LocalDate endTime;

    private String studentPhone;

}
