package com.pwy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.clients.CourseClient;
import com.pwy.clients.UserClient;
import com.pwy.common.CustomException;
import com.pwy.common.PaginationRequest;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.CourseFeignVo;
import com.pwy.entity.SortRule;
import com.pwy.entity.TeacherVo;
import com.pwy.entity.dto.*;
import com.pwy.entity.other.QuesSpeak;
import com.pwy.entity.other.QuesView;
import com.pwy.entity.other.QuestionCate;
import com.pwy.entity.pojo.*;
import com.pwy.entity.vo.*;
import com.pwy.enums.ExamRecordsStatusEnum;
import com.pwy.enums.ExamStatusEnum;
import com.pwy.enums.QuestionTypeEnum;
import com.pwy.service.*;
import com.pwy.repository.ExamRepository;
import com.pwy.utils.SecurityContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class ExamServiceImpl extends ServiceImpl<ExamRepository, Exam>
        implements ExamService {
    @Autowired
    private QueBaseService queBaseService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ExamQueService examQueService;

    @Autowired
    private CourseClient courseClient;

    @Autowired
    private UserClient userClient;

    @Autowired
    private ExamRepository examRepository;
    @Autowired
    private QueOptionsService queOptionsService;
    @Autowired
    private MyCourseService myCourseService;

    @Autowired
    private ExamRecordsService examRecordsService;

    @Autowired
    private ExamAnswersService examAnswersService;

    @Transactional
    @Override
    public Result addExam(AddExam addExam) {
        Exam exam = new Exam();
        exam.setAttemptLimit(addExam.getMaxAttempt());
        exam.setCourseId(addExam.getCourseId());
        exam.setStartTime(addExam.getStartTime());
        exam.setEndTime(addExam.getEndTime());
        exam.setIsOrder(addExam.getIsOrder());
        exam.setPassingScore(addExam.getPassingScore());
        exam.setTeacherId(Integer.valueOf(SecurityContext.getUser().getId()));
        exam.setTopic(addExam.getTopic());
        exam.setStatus(ExamStatusEnum.UNDER_REVIEW);
        exam.setDuration(addExam.getDuration());
        //计算考试的总分
        List<String> questionIds = addExam.getQuestionIds();
        List<QueBase> ques = queBaseService.listByIds(questionIds);
        BigDecimal total = new BigDecimal(0L);
        for (QueBase que : ques) {
            BigDecimal score = que.getScore();
            total = total.add(score);
        }
        exam.setTotal(total);
        save(exam);
        //保存考试-题目对应表
        //将题目按题型进行排序
        Map<Short, List<QueBase>> queOrderMap = new TreeMap<>(); //这个是有序的，键的值将从小到大
        for (QueBase que : ques) {
            String type = que.getQuestionType().getValue();
            Short order = Objects.requireNonNull(QuestionTypeEnum.getByValue(type)).getOrder();
            queOrderMap.computeIfAbsent(order, ArrayList::new).add(que);
        }
        List<ExamQue> examQueList = new ArrayList<>();
        //sort计数器
        int sortCount = 1;
        for (Map.Entry<Short, List<QueBase>> entry : queOrderMap.entrySet()) {
            List<QueBase> value = entry.getValue();
            for (QueBase queBase : value) {
                examQueList.add(new ExamQue(UUID.randomUUID().toString(true), exam.getId(), queBase.getId(), sortCount));
                sortCount++;
            }
        }

        examQueService.saveBatch(examQueList);
        return Result.success("考试已成功提交审核！");
    }

    @Override
    public Result queryMyExam(PaginationRequest<QueryExam> request) {
        PaginationResult<ExamVo> pr = new PaginationResult<>(Collections.emptyList(), 0L);
        QueryExam condition = request.getCondition();
        Page<Exam> p = new Page<>(request.getPage(), request.getPageSize());
        LambdaQueryWrapper<Exam> lqw = new LambdaQueryWrapper<>();
        lqw.eq(StringUtils.isNotBlank(condition.getCourseId()), Exam::getCourseId, condition.getCourseId());
        lqw.like(StringUtils.isNotBlank(condition.getTopic()), Exam::getTopic, condition.getTopic());
        lqw.eq(condition.getStatus() != null, Exam::getStatus, condition.getStatus());
        lqw.eq(Exam::getTeacherId, SecurityContext.getUser().getId());
        SortRule sortRule = condition.getSortRule();
        if (sortRule != null && StringUtils.isNotBlank(sortRule.getField())) {
            String field = sortRule.getField();
            switch (field) {
                case "startTime" -> lqw.orderBy(true, sortRule.getSort().equals("asc"), Exam::getStartTime);
                case "endTime" -> lqw.orderBy(true, sortRule.getSort().equals("asc"), Exam::getEndTime);
                case "createTime" -> lqw.orderBy(true, sortRule.getSort().equals("asc"), Exam::getCreateTime);
                case "updateTime" -> lqw.orderBy(true, sortRule.getSort().equals("asc"), Exam::getUpdateTime);
                default -> throw new CustomException("排序字段不存在！");
            }
        }
        Page<Exam> page = this.page(p, lqw);
        List<Exam> records = page.getRecords();
        if (records == null || records.isEmpty()) {
            pr.setTotal(0L);
            return Result.success(pr);
        }
        List<ExamVo> result = BeanUtil.copyToList(records, ExamVo.class);
        long total = page.getTotal();
        pr.setTotal(total);
        List<String> ids = new ArrayList<>();
        Map<String, List<ExamVo>> map = new HashMap<>();
        for (ExamVo record : result) {
            ids.add(record.getCourseId());
            map.computeIfAbsent(record.getCourseId(), s -> new ArrayList<>()).add(record);
        }
        List<CourseFeignVo> courses = courseClient.batchGetById(ids);
        if (courses == null) return Result.error("课程不存在！");
        for (CourseFeignVo c : courses) {
            List<ExamVo> examVos = map.get(c.getId());
            for (ExamVo examVo : examVos) {
                examVo.setCourseName(c.getName());
            }
        }
        pr.setData(result);
        return Result.success(pr);
    }

    @Override
    public Result getQuestion(String examId) {
        //先获取考试的基本信息
        Exam examBase = getById(examId);
        if (examBase == null) return Result.error("考试不存在！");
        //获取出考试的题目(包含其题目的基本信息)
        List<GetQues> queBases = examRepository.getQueBase(examId);
        Map<String, List<GetQues>> queGroup = queBases.stream()
                .collect(Collectors.groupingBy(
                        q -> q.getQueBase().getQuestionType().getValue(),
                        LinkedHashMap::new,  // 指定使用LinkedHashMap
                        Collectors.toList()
                ));
        List<GetQues> singleQues = queGroup.get(QuestionTypeEnum.SINGLE_CHOICE.getValue()); //单选题部分
        getChoiceOptions(singleQues);
        List<GetQues> multiQues = queGroup.get(QuestionTypeEnum.MULTIPLE_CHOICE.getValue()); //多选题部分
        getChoiceOptions(multiQues);
        ExamDetail examDetail = new ExamDetail();
        examDetail.setExamBase(examBase);
        List<QuestionCate> cateQue = new ArrayList<>();
        for (Map.Entry<String, List<GetQues>> entry : queGroup.entrySet()) {
            String key = entry.getKey();
            List<GetQues> value = entry.getValue();
            cateQue.add(new QuestionCate(key, value));
        }
        examDetail.setQuestionList(cateQue);
        return Result.success(examDetail);
    }

    @Override
    public Result searchExam(PaginationRequest<SearchExam> request) {
        Page<Exam> p = new Page<>(request.getPage(), request.getPageSize());
        PaginationResult<ExamVo> pr = new PaginationResult<>(Collections.emptyList(), 0L);
        LambdaQueryWrapper<Exam> lqw = new LambdaQueryWrapper<>();
        SearchExam condition = request.getCondition();
        String courseId = condition.getCourseId();
        lqw.eq(StringUtils.isNotBlank(courseId), Exam::getCourseId, courseId);
        String teacherId = condition.getTeacherId();
        lqw.eq(StringUtils.isNotBlank(teacherId), Exam::getTeacherId, teacherId);
        String topic = condition.getTopic();
        lqw.like(StringUtils.isNotBlank(topic), Exam::getTopic, topic);
        Short status = condition.getStatus();
        if (status != null) {
            lqw.eq(Exam::getStatus, status);
        }
        Page<Exam> page = this.page(p, lqw);
        long total = page.getTotal();
        List<Exam> records = page.getRecords();
        if (records == null || records.isEmpty()) {
            pr.setTotal(0L);
            return Result.success(pr);
        }
        List<ExamVo> examVos = BeanUtil.copyToList(records, ExamVo.class);
        List<String> courseIds = examVos.stream().map(ExamVo::getCourseId).toList(); //课程id集合
        List<Integer> teacherIds = examVos.stream().map(ExamVo::getTeacherId).toList(); //教师id集合
        List<CourseFeignVo> courses = courseClient.batchGetById(courseIds);
        Map<String, List<ExamVo>> courseGroup = examVos.stream().collect(Collectors.groupingBy(ExamVo::getCourseId));//按照课程分组
        for (CourseFeignVo c : courses) {
            for (ExamVo examVo : courseGroup.get(c.getId())) {
                examVo.setCourseName(c.getName());
                examVo.setCoverUrl(c.getCoverUrl());
            }
        }
        Map<Integer, List<ExamVo>> teacherGroup = examVos.stream().collect(Collectors.groupingBy(ExamVo::getTeacherId)); //按照教师分组
        List<TeacherVo> teachers = userClient.batchGetTeacherByIds(teacherIds);
        for (TeacherVo teacher : teachers) {
            for (ExamVo examVo : teacherGroup.get(teacher.getId())) {
                examVo.setTeacherName(teacher.getName());
            }
        }
        pr.setData(examVos);
        pr.setTotal(total);
        return Result.success(pr);
    }

    @Override
    public Result review(ReviewParams params) {
        String examId = params.getExamId();
        Exam exam = getById(examId);
        if (exam == null) return Result.error("考试不存在！");
        ExamStatusEnum status = exam.getStatus();
        if (!status.equals(ExamStatusEnum.UNDER_REVIEW)) return Result.error("考试状态不合法！");
        LambdaUpdateWrapper<Exam> luw = new LambdaUpdateWrapper<>();
        ExamStatusEnum updateStatus = params.getStatus();
        luw.set(Exam::getStatus, updateStatus.getCode());
        if (updateStatus.equals(ExamStatusEnum.UN_PASSED)) {
            luw.set(Exam::getReason, params.getReason());
        } else if (updateStatus.equals(ExamStatusEnum.PENDING_PUBLISH)) {
            exam.setReason(null); //清空审核不通过原因
            luw.set(Exam::getReason, null);
        }
        luw.eq(Exam::getId, examId);
        update(luw);
        return Result.success("操作成功！");
    }

    @Override
    public Result reviewAgain(ReviewParams params) {
        String examId = params.getExamId();
        Exam exam = getById(examId);
        if (exam == null) return Result.error("考试不存在！");
        ExamStatusEnum status = exam.getStatus();
        if (!status.equals(ExamStatusEnum.UN_PASSED)) {
            return Result.error("考试状态不合法！");
        }
        //将考试状态修改为审核中
        exam.setStatus(ExamStatusEnum.UNDER_REVIEW);
        updateById(exam);
        return Result.success("操作成功！");
    }

    @Transactional
    @Override
    public Result publish(String examId) {
        Exam exam = getById(examId);
        if (exam == null) return Result.error("考试不存在！");
        ExamStatusEnum status = exam.getStatus();
        if (!status.equals(ExamStatusEnum.PENDING_PUBLISH)) return Result.error("该考试不能够发布！");
        LocalDateTime startTime = exam.getStartTime();
        if (startTime.isBefore(LocalDateTime.now())) return Result.error("考试时间已过，请重新设置考试时间！");
        //修改考试的状态为未开始
        exam.setStatus(ExamStatusEnum.NOT_START);
        updateById(exam);
        //将考试id存入redis的zset中
        long score = startTime.atZone(ZoneId.of("UTC"))
                .toInstant()
                .toEpochMilli();
        redisTemplate.opsForZSet().add(RedisConstant.UN_START_EXAM_ZSET_KEY, examId, score);
        return Result.success("考试发布成功！");

    }

    @Override
    public Result updateExamDate(String examId, LocalDateTime startTime, LocalDateTime endTime) {
        Exam exam = getById(examId);
        if (exam == null) return Result.error("考试不存在！");
        //只有已经通过审核了的考试才能修改考试时间
        ExamStatusEnum status = exam.getStatus();
        if (!status.equals(ExamStatusEnum.PENDING_PUBLISH)) return Result.error("该考试不能修改时间！");
        exam.setStartTime(startTime);
        exam.setEndTime(endTime);
        updateById(exam);
        return Result.success("修改成功！");
    }

    @Override
    public Result getMyExam(String courseId, Short statusEnum) {
        //判断状态值是否合法 -1为查询全部，为合法值
        if (statusEnum != -1 && !ExamStatusEnum.isStatusLegal(statusEnum)) return Result.error("状态值不合法！");
        //判断该课程是否是该学生拥有
        CourseFeignVo course = courseClient.getById(courseId);
        if (course == null) return Result.error("您没有购买该课程！");
        LambdaQueryWrapper<Exam> lqw = new LambdaQueryWrapper<>();
        lqw.eq(Exam::getCourseId, courseId);
        if (statusEnum != -1 &&
                (statusEnum.equals(ExamStatusEnum.NOT_START.getCode()) ||
                        statusEnum.equals(ExamStatusEnum.IN_PROGRESS.getCode()) ||
                        statusEnum.equals(ExamStatusEnum.TERMINATE.getCode()))) {
            lqw.eq(Exam::getStatus, statusEnum);
        } else {
            lqw.ge(Exam::getStatus, ExamStatusEnum.NOT_START.getCode());
        }
        //这个数据量不是太多，直接查询全部(未开始，进行中，已结束)
        List<Exam> exams = this.list(lqw);
        if (exams.isEmpty()) return Result.success();
        //查询出我的考试记录
        List<String> examIds = exams.stream().map(Exam::getId).toList();
        LambdaQueryWrapper<ExamRecords> lqwRecords = new LambdaQueryWrapper<>();
        lqwRecords.in(ExamRecords::getExamId, examIds);
        lqwRecords.orderByAsc(ExamRecords::getStartTime);
        List<ExamRecords> records = examRecordsService.list(lqwRecords); //考试记录
        List<MyExamVo> result = new ArrayList<>();
        for (Exam exam : exams) {
            MyExamVo myExamVo = new MyExamVo();
            myExamVo.setExam(exam);
            result.add(myExamVo);

        }
        if (records == null || records.isEmpty()) return Result.success(result);
        Map<String, List<MyExamVo>> resultGroup = result.stream().collect(Collectors.groupingBy(r -> r.getExam().getId()));

        Map<String, List<ExamRecords>> recordsGroup = records.stream().collect(Collectors.groupingBy(ExamRecords::getExamId, LinkedHashMap::new, Collectors.toList()));
        for (Map.Entry<String, List<ExamRecords>> entry : recordsGroup.entrySet()) {
            String examId = entry.getKey();
            List<ExamRecords> value = entry.getValue(); //该考试下的考试记录
            resultGroup.get(examId).get(0).setRecords(value);
        }
        return Result.success(result);
    }

    @Override
    public Result doExam(String recordId, String examId) {
        //获取考试信息
        Exam exam = getById(examId);
        if (exam == null) return Result.error("考试不存在！");
        ExamStatusEnum examStatus = exam.getStatus();
        if (!examStatus.equals(ExamStatusEnum.IN_PROGRESS)) return Result.error("该考试" + examStatus.getName() + "！");
        //查询该考试记录是否存在
        ExamRecords record = examRecordsService.getById(recordId);
        if (record == null) return Result.error("考试记录不存在！");
        if (!record.getExamId().equals(examId)) return Result.error("考试记录与考试不符！");
        //首先查询出考试题目基本信息以及用户作答情况
        List<QuesSpeak> quesSpeak = examRepository.getQuesSpeak(examId, recordId, SecurityContext.getUser().getId());
        if (quesSpeak.isEmpty()) return Result.success(quesSpeak);
        //将题目按照题目类型进行分组
        Map<QuestionTypeEnum, List<QuesSpeak>> quesGroup = quesSpeak.stream().collect(Collectors.groupingBy(QuesSpeak::getQuestionType, LinkedHashMap::new, Collectors.toList()));
        List<QuesSpeak> singleQues = quesGroup.get(QuestionTypeEnum.SINGLE_CHOICE);
        getChoiceOptionsForQuesSpeak(singleQues);
        List<QuesSpeak> multiQues = quesGroup.get(QuestionTypeEnum.MULTIPLE_CHOICE);
        getChoiceOptionsForQuesSpeak(multiQues);
        DoExam doExam = new DoExam();
        List<DoExam.QuesCateDo> quesCateList = new ArrayList<>();
        for (Map.Entry<QuestionTypeEnum, List<QuesSpeak>> entry : quesGroup.entrySet()) {
            QuestionTypeEnum type = entry.getKey();
            List<QuesSpeak> value = entry.getValue();
            quesCateList.add(new DoExam.QuesCateDo(type.getValue(), value));
        }
        doExam.setExamBase(exam);
        doExam.setQuestionList(quesCateList);
        //判断出题是否有序
        Boolean isOrder = exam.getIsOrder();
        if (!isOrder) {
            int sortCount = 1;
            List<DoExam.QuesCateDo> questionList = doExam.getQuestionList();
            for (DoExam.QuesCateDo questionCate : questionList) {
                List<QuesSpeak> ques = questionCate.getQuestions();
                Collections.shuffle(ques); //打乱题
                for (QuesSpeak que : ques) {
                    que.setSortOrder(sortCount);
                    sortCount++;
                }
            }
        }
        //传递考试开始时间
        doExam.setStartTime(record.getStartTime());
        //返回数据
        return Result.success(doExam);
    }

    @Override
    public Result tryExam(String examId, String courseId) {
        Exam exam = getById(examId);
        if (exam == null) return Result.error("考试不存在！");
        //判断考试是否开始
        ExamStatusEnum status = exam.getStatus();
        if (!status.equals(ExamStatusEnum.IN_PROGRESS)) return Result.error("考试" + status.getName() + "！");
        //判断该用户是否拥有该课程
        LambdaQueryWrapper<MyCourse> lqw = new LambdaQueryWrapper<>();
        String studentId = SecurityContext.getUser().getId();
        lqw.eq(MyCourse::getCourseId, courseId);
        lqw.eq(MyCourse::getStudentId, studentId);
        MyCourse isHave = myCourseService.getOne(lqw);
        if (isHave == null || !courseId.equals(exam.getCourseId())) return Result.error("您没有该课程！");
        Integer attemptLimit = exam.getAttemptLimit(); //考试最大重考次数
        //获取该用户的考试记录
        LambdaQueryWrapper<ExamRecords> lqwRecords = new LambdaQueryWrapper<>();
        lqwRecords.eq(ExamRecords::getUserId, studentId);
        lqwRecords.eq(ExamRecords::getExamId, examId);
        lqwRecords.orderByAsc(ExamRecords::getStartTime);
        List<ExamRecords> records = examRecordsService.list(lqwRecords);
        //查看考试记录中是否有考试正在进行，如果有，则返回，继续考试,如果考试存在正在批阅的，不允许去考试
        if (!records.isEmpty()) {
            ExamRecords examRecords = records.get(records.size() - 1);
            if (examRecords.getStatus().equals(ExamRecordsStatusEnum.IN_PROGRESS)) {
                //继续考试
                return Result.success(examRecords.getId(), null);
            }else if (examRecords.getStatus().equals(ExamRecordsStatusEnum.UNDER_REVIEW)){
                return Result.error("考试正在批阅中！");
            }
            if (records.size() >= attemptLimit + 1) return Result.error("考试次数已耗尽！");
        }

        //允许生成考试记录,并返回考试记录id
        ExamRecords record = new ExamRecords();
        record.setExamId(examId);
        record.setStatus(ExamRecordsStatusEnum.IN_PROGRESS);
        record.setStartTime(LocalDateTime.now());
        record.setUserId(studentId);
        examRecordsService.save(record);
        return Result.success(record.getId(), null);
    }

    @Transactional
    @Override
    public Result saveExam(List<QueAnswer> queAnswers, String recordId) {
        ExamRecords record = examRecordsService.getById(recordId);
        if (record == null) return Result.error("考试记录不存在！");
        ExamRecordsStatusEnum recordStatus = record.getStatus();
        if (!recordStatus.equals(ExamRecordsStatusEnum.IN_PROGRESS))
            return Result.error("该考试" + recordStatus.getName() + "！");
        examRepository.saveExam(queAnswers, recordId, record.getExamId());
        return Result.success("保存成功！完成后请及时提交考试！");
    }

    @Transactional
    @Override
    public Result submitExam(List<QueAnswer> queAnswers, String recordId) {
        ExamRecords record = examRecordsService.getById(recordId);
        if (record == null) return Result.error("考试记录不存在！");
        ExamRecordsStatusEnum recordStatus = record.getStatus();
        if (!recordStatus.equals(ExamRecordsStatusEnum.IN_PROGRESS))
            return Result.error("该场考试记录" + recordStatus.getName() + "！");
        String examId = record.getExamId();
        Exam exam = getById(examId);
        ExamStatusEnum examStatus = exam.getStatus();
        if (!examStatus.equals(ExamStatusEnum.IN_PROGRESS))
            return Result.error("该考试" + examStatus.getName() + "！"); //只要进行中的考试才能够提交
        examRepository.saveExam(queAnswers, recordId, examId); //保存考试答题内容
        //将该考试记录设置为批阅中
        record.setStatus(ExamRecordsStatusEnum.UNDER_REVIEW);
        record.setSubmitTime(LocalDateTime.now()); //设计提交时间
        examRecordsService.updateById(record);
        //自动批阅选择题，判断题部分
        examQueService.autoReadOver(examId, recordId);
        return Result.success("考试已成功提交！");
    }

    @Override
    public Result readOver(String recordId) {
        ExamRecords record = examRecordsService.getById(recordId);
        if (record == null) return Result.error("考试记录不存在！");
        if (!record.getStatus().equals(ExamRecordsStatusEnum.UNDER_REVIEW))
            return Result.error("该场考试不允许批阅！"); //只有状态为待批阅的考试才可以批阅
        String examId = record.getExamId(); //对应的考试
        List<ReadOver> readOvers = examRepository.readOver(examId,recordId);
        return Result.success(readOvers);
    }

    @Transactional
    @Override
    public Result submitReadOver(String recordId, List<QueReadOverItem> queReadOverItems) {
        ExamRecords record = examRecordsService.getById(recordId);
        if(record==null) return Result.error("考试记录不存在！");
        String examId = record.getExamId();
        //获取需要手动打分的题目
        List<ReadOver> needReadOverList= examRepository.getHeadReadOverQues(examId,recordId);
        if(!needReadOverList.isEmpty()){
            if(queReadOverItems.isEmpty()) return Result.error("请对题目进行评分！");
            //按照题目将分值进行分组
            Map<String,QueReadOverItem> scoreGroup=new HashMap<>();
            List<ExamAnswers> updateList=new ArrayList<>(); //更新队列
            queReadOverItems.forEach(q->scoreGroup.put(q.getQueId(),q));
            for (ReadOver readOver : needReadOverList) {
                String queId = readOver.getId();//题目的id
                QueReadOverItem item = scoreGroup.get(queId);
                if(item==null) return Result.error("请对题目："+queId+"进行评分！");
                BigDecimal score = readOver.getScore(); //最高得分
                BigDecimal grantScore = item.getScore(); //评分
                if(grantScore.compareTo(score)>0) return Result.error("评分不能高于题目分值");
                ExamAnswers ea=new ExamAnswers();
                ea.setId(readOver.getSpeakId());
                ea.setScore(grantScore);
                updateList.add(ea);
            }
            examAnswersService.updateBatchById(updateList);
        }
        //将考试记录修改为已完成,并统计最终得分
        record.setStatus(ExamRecordsStatusEnum.COMPLETED);
        BigDecimal finalScore = new BigDecimal(0L);
        LambdaQueryWrapper<ExamAnswers> lqwEA=new LambdaQueryWrapper<>();
        lqwEA.eq(ExamAnswers::getExamId,examId);
        lqwEA.eq(ExamAnswers::getRecordId,recordId);
        List<ExamAnswers> list = examAnswersService.list(lqwEA);
        for (ExamAnswers answers : list) {
            BigDecimal score = answers.getScore();
            if(score!=null){
                finalScore = finalScore.add(score);
            }
        }
        record.setScore(finalScore);
        record.setReadOverTime(LocalDateTime.now()); //设置批阅时间
        examRecordsService.updateById(record);
        return Result.success("批阅成功！");
    }

    @Override
    public Result viewExam(String examId,String recordId) {
        Exam exam = getById(examId);
        if(exam==null) return Result.error("考试不存在！");
        ExamStatusEnum status = exam.getStatus();
        if(!status.equals(ExamStatusEnum.TERMINATE)) return Result.error("考试目前不允许查看！"); //只有已经结束的考试才能查询记录
        ViewExam ve=new ViewExam();
        ve.setExamBase(exam);
        //如果没传递记录id,则查询最好的成绩
        String queryRecordId=null;
        String userId = SecurityContext.getUser().getId();
        if(recordId!=null){
           queryRecordId=recordId;
          ve.setRecord(examRecordsService.getById(queryRecordId));
        }else {
            LambdaQueryWrapper<ExamRecords> lqwER=new LambdaQueryWrapper<>();
            lqwER.eq(ExamRecords::getExamId,examId);
            lqwER.eq(ExamRecords::getUserId, userId);
            lqwER.orderByDesc(ExamRecords::getScore);
            lqwER.last("limit 1");
            ExamRecords record = examRecordsService.getOne(lqwER);
            if(record!=null)  {
                ve.setRecord(record);
                queryRecordId=record.getId();
            }

        }
        List<QuesView> ques = examRepository.viewExam(examId,queryRecordId,userId);
        LinkedHashMap<QuestionTypeEnum, List<QuesView>> quesGroup = ques.stream().collect(Collectors.groupingBy(QuesView::getQuestionType, LinkedHashMap::new, Collectors.toList()));
        List<QuesView> singleQues = quesGroup.get(QuestionTypeEnum.SINGLE_CHOICE); //单选题
        List<QuesView> multiQues = quesGroup.get(QuestionTypeEnum.MULTIPLE_CHOICE); //多选题
        getChoiceOptionsForQuesView(singleQues);
        getChoiceOptionsForQuesView(multiQues);
        List<ViewExam.QuesCateView> quesCateViews=new ArrayList<>();
        for (Map.Entry<QuestionTypeEnum, List<QuesView>> entry : quesGroup.entrySet()) {
            quesCateViews.add(new ViewExam.QuesCateView(entry.getKey().getValue(),entry.getValue()));
        }
        ve.setQuestionList(quesCateViews);
        return Result.success(ve);
    }


    private void getChoiceOptions(List<GetQues> choiceQues) {
        if (choiceQues != null && !choiceQues.isEmpty()) {
            List<String> Ids = choiceQues.stream().map(s -> s.getQueBase().getId()).toList(); //单/多选题所有的id
            LambdaQueryWrapper<QueOptions> lqw = new LambdaQueryWrapper<>();
            lqw.in(QueOptions::getQueId, Ids);
            lqw.orderByAsc(QueOptions::getSortOrder);
            List<QueOptions> ChoiceOptions = queOptionsService.list(lqw);
            Map<String, List<QueOptions>> choiceGroup = ChoiceOptions.stream().collect(Collectors.groupingBy(QueOptions::getQueId));
            choiceQues.forEach((s) -> s.setMetadata(Map.of("choiceOptions", choiceGroup.get(s.getQueBase().getId()))));
        }
    }

    private void getChoiceOptionsForQuesSpeak(List<QuesSpeak> choiceQues) {
        if (choiceQues != null && !choiceQues.isEmpty()) {
            List<String> ids = choiceQues.stream().map(QuesSpeak::getId).toList();
            LambdaQueryWrapper<QueOptions> lqw = new LambdaQueryWrapper<>();
            lqw.in(QueOptions::getQueId, ids);
            lqw.orderByAsc(QueOptions::getSortOrder);
            List<QueOptions> ChoiceOptions = queOptionsService.list(lqw);
            List<QueOptionsVo> queOptionsVos = BeanUtil.copyToList(ChoiceOptions, QueOptionsVo.class);
            Map<String, List<QueOptionsVo>> choiceGroup = queOptionsVos.stream().collect(Collectors.groupingBy(QueOptionsVo::getQueId));
            choiceQues.forEach((s) -> s.setMetadata(Map.of("choiceOptions", choiceGroup.get(s.getId()))));
        }
    }

    private void  getChoiceOptionsForQuesView(List<QuesView> choiceQues) {
        if (choiceQues != null && !choiceQues.isEmpty()) {
            List<String> ids = choiceQues.stream().map(QuesView::getId).toList();
            LambdaQueryWrapper<QueOptions> lqw = new LambdaQueryWrapper<>();
            lqw.in(QueOptions::getQueId, ids);
            lqw.orderByAsc(QueOptions::getSortOrder);
            List<QueOptions> ChoiceOptions = queOptionsService.list(lqw);
            Map<String, List<QueOptions>> choiceGroup = ChoiceOptions.stream().collect(Collectors.groupingBy(QueOptions::getQueId));
            choiceQues.forEach((s) -> s.setMetadata(Map.of("choiceOptions", choiceGroup.get(s.getId()))));
        }
    }
}




