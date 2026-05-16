import type { PageQuery, PageResult, ResponseData } from "@/types/Common"
import type { addExam, ExamDetail, ExamRecordsVo, ExamVo, QueBase, QueryExamParams, QueryQuestionParams, QuestionOptions, ReadOver } from "@/types/Exam"
import instance from "@/utils/http"

//添加题目
export const addQuestionAPI = (question: QuestionOptions) => {
  return instance.post('/learn/question/addQuestion', question)
}
//分页查询题目
export const queryQuestionAPI = (params: PageQuery<QueryQuestionParams>) => {
  return instance.post<ResponseData<PageResult<QueBase[]>>>('/learn/question/listById', params)
}
//批量删除题目
export const batchDelQuestionAPI = (ids: string[]) => {
  return instance.delete('/learn/question/batchDel', { data: ids })
}
//获取题目详情
export const getQuestionDetailAPI = (id: string) => {
  return instance.get<ResponseData<QuestionOptions>>(`/learn/question/getById/${id}`)
}
//修改题目
export const updateQuetionAPI = (question: QuestionOptions) => {
  return instance.put('/learn/question/update', question)
}
//获取某课程下的全部题库
export const getQuestionListAPI = (courseId: string) => {
  return instance.get<ResponseData<QueBase[]>>(`/learn/question/listByCourseId/${courseId}`)
}
//添加考试
export const addExamAPI = (params: addExam) => {
  return instance.post('/learn/exam/add', params)
}
//查询我的考试
export const queryMyExamAPI = (request: PageQuery<QueryExamParams>) => {
  return instance.post<ResponseData<PageResult<ExamVo[]>>>('/learn/exam/query', request)
}
//获取考试题目
export const getExamQuestionAPI = (examId: string) => {
  return instance.get<ResponseData<ExamDetail>>('/learn/exam/getQuestion', { params: { examId } })
}
//重新提交审核
export const reviewAgainAPI = (params: { examId: string }) => {
  return instance.post('/learn/exam/reviewAgain', params)
}
//发布考试
export const publishExamAPI = (examId: string) => {
  return instance.put(`/learn/exam/publish/${examId}`)
}
//修改考试日期
export const updateExamDateAPI = (params: { examId: string, startTime: string, endTime: string }) => {
  return instance.put('/learn/exam/updateExamDate', {}, { params })
}
//分页获取考试记录
export const listExamRecordAPI = (request: PageQuery<{ status: number, examId: string }>) => {
  return instance.post<ResponseData<PageResult<ExamRecordsVo[]>>>('/learn/examRecords/listRecords', request)
}
//阅卷
export const readOverAPI = (recordId: string) => {
  return instance.get<ResponseData<ReadOver[]>>('/learn/exam/readOver', { params: { recordId } })
}
//提交批阅
export const submitReadOverAPI = (recordId: string, items: { queId: string, score: number }[]) => {
  return instance.post('/learn/exam/readOver/submit', items, { params: { recordId } })
}
//获取考试及格数
export const getExamPassingNumberAPI = (examId: string) => {
  return instance.get<ResponseData<{ total: number, passCount: number, maxScore: number, minScore: number }>>('/learn/exam/echarts/passNumber', { params: { examId } })
}
