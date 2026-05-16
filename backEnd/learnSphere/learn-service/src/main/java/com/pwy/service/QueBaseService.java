package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.dto.AddQuestion;
import com.pwy.entity.dto.QueryQuestions;
import com.pwy.entity.pojo.QueBase;

import java.util.List;

public interface QueBaseService extends IService<QueBase> {
    Result addQuestion(AddQuestion addQuestion);

    Result queryQuestions(PaginationRequest<QueryQuestions> request);

    Result batchDel(List<String> ids);

    Result getQuestionById(String id);

    Result updateQuestion(AddQuestion addQuestion);

    Result listById(String courseId);
}
