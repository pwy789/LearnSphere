package com.pwy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.clients.UserClient;
import com.pwy.common.PaginationRequest;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.entity.StudentVo;
import com.pwy.entity.dto.ExamRecordQuery;
import com.pwy.entity.pojo.ExamRecords;
import com.pwy.entity.vo.ExamRecordsVo;
import com.pwy.repository.ExamRecordsRepository;
import com.pwy.service.ExamRecordsService;
import com.pwy.utils.SecurityContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExamRecordsServiceImpl extends ServiceImpl<ExamRecordsRepository, ExamRecords> implements ExamRecordsService {

    @Autowired
    private UserClient userClient;
    @Override
    public Result listRecords(PaginationRequest<ExamRecordQuery> request) {
        Page<ExamRecords> p=new Page<>(request.getPage(),request.getPageSize());
        ExamRecordQuery condition = request.getCondition();
        Short status = condition.getStatus();
        LambdaQueryWrapper<ExamRecords> lqwRecord=new LambdaQueryWrapper<>();
        if(status==-1){
            //查询全部(>=1)
           lqwRecord.ge(ExamRecords::getStatus,1);
        }else {
            lqwRecord.eq(ExamRecords::getStatus,status);
        }
        String examId = condition.getExamId();
        lqwRecord.eq(ExamRecords::getExamId,examId);
        Page<ExamRecords> page = this.page(p, lqwRecord);
        PaginationResult<ExamRecordsVo> pr=new PaginationResult<>(Collections.emptyList(),0L);
        List<ExamRecords> records = page.getRecords();
        if(records.isEmpty()) return Result.success(pr);

        Map<String, List<ExamRecords>> groupByUserId = records.stream().collect(Collectors.groupingBy(ExamRecords::getUserId));
        List<String> userIds = records.stream().map(ExamRecords::getUserId).toList();
        List<StudentVo> studentsInfo = userClient.batchGetStudentByIds(userIds);
        List<ExamRecordsVo> res=new ArrayList<>();
        studentsInfo.forEach(s->{
            for (ExamRecords examRecords : groupByUserId.get(s.getId())) {
                ExamRecordsVo erv = BeanUtil.copyProperties(examRecords, ExamRecordsVo.class);
                erv.setAnswerer(s.getNickname());
                res.add(erv);
            }
        });
        pr.setTotal(page.getTotal());
        pr.setData(res);
       return Result.success(pr);
    }

    @Override
    public Result myExamRecord(String examId) {
        LambdaQueryWrapper<ExamRecords> lqw=new LambdaQueryWrapper<>();
        lqw.eq(ExamRecords::getExamId,examId);
        lqw.eq(ExamRecords::getUserId, SecurityContext.getUser().getId());
        List<ExamRecords> myRecords = this.list(lqw);
        return Result.success(myRecords);
    }
}
