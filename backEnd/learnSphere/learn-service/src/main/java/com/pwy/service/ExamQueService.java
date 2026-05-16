package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.entity.pojo.ExamQue;


/**
* @author 彭文宇
* @description 针对表【exam_que(考试-题目对应表)】的数据库操作Service
* @createDate 2025-09-26 17:42:09
*/
public interface ExamQueService extends IService<ExamQue> {
   void autoReadOver(String examId,String recordId);
}
