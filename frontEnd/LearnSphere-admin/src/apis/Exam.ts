import type { PageQuery, PageResult, ResponseData } from "@/types/Common"
import type { ExamDetail, ExamVo, searchExamCondition } from "@/types/Exam"
import instance from "@/utils/http"

//获取待考试数据
export const getExamDataAPI = (condition: PageQuery<searchExamCondition>) => {
  return instance.post<ResponseData<PageResult<ExamVo>>>('/learn/exam/search', condition)
}
//获取考试题目
export const getExamQuestionAPI = (examId: string) => {
  return instance.get<ResponseData<ExamDetail>>('/learn/exam/getQuestion', { params: { examId } })
}
//审核考试
export const reviewExamAPI = (params: { examId: string, status: 1 | 2, reason?: string }) => {
  return instance.post('/learn/exam/review', params)
}