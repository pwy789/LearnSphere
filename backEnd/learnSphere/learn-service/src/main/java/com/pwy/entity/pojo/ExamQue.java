package com.pwy.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExamQue {

    private String id;

    private String examId;

    private String queId;

    private Integer sortOrder;
}
