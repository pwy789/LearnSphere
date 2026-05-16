package com.pwy.entity.dto;

import lombok.Data;
//学生详情页搜索学生的课程
@Data
public class StudentDetailDto {
    private Integer page;

    private Integer pageSize;

    private String userId;
}
