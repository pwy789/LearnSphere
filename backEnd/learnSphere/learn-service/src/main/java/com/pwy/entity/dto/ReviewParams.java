package com.pwy.entity.dto;

import com.pwy.enums.ExamStatusEnum;
import lombok.Data;
//审核考试参数
@Data
public class ReviewParams {

    private String examId;

    private String reason;

    private ExamStatusEnum status;
}
