package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.dto.ExamRecordQuery;
import com.pwy.entity.pojo.ExamRecords;

public interface ExamRecordsService extends IService<ExamRecords> {
    Result listRecords(PaginationRequest<ExamRecordQuery> request);

    Result myExamRecord(String examId);
}
