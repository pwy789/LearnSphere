package com.pwy.repository;

import com.pwy.entity.dto.QueAnswer;
import com.pwy.entity.other.QuesSpeak;
import com.pwy.entity.other.QuesView;
import com.pwy.entity.pojo.Exam;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pwy.entity.pojo.QueBase;
import com.pwy.entity.vo.ExamPassEcharts;
import com.pwy.entity.vo.GetQues;
import com.pwy.entity.vo.ReadOver;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


@Repository
public interface ExamRepository extends BaseMapper<Exam> {

    List<GetQues> getQueBase(String examId);

    List<QuesSpeak> getQuesSpeak(@Param("examId") String examId,@Param("recordId") String recordId,@Param("userId") String userId);

    void saveExam(@Param("answers") List<QueAnswer> queAnswers,@Param("recordId") String recordId,@Param("examId") String examId);

    List<ReadOver> readOver(@Param("examId")String examId,@Param("recordId")String recordId);

    List<ReadOver> getHeadReadOverQues(@Param("examId") String examId,@Param("recordId") String recordId);

    List<QuesView> viewExam(@Param("examId") String examId,@Param("recordId") String recordId,@Param("userId") String userId);

    ExamPassEcharts getExamPassEcharts(@Param("examId") String examId, @Param("passScore")Double  passScore);

    List<Map<String,Object>> getTodayExamStatistics(@Param("startTime") LocalDateTime startTime, @Param("endTime")LocalDateTime endTime);
}




