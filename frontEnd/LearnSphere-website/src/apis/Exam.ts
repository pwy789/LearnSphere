import type { ResponseData } from "@/types/Common"
import type { DoExam, Exam, ExamRecord, MyExam, ViewExam } from "@/types/Exam"
import instance from "@/utils/http"

//获取我的考试
export const getMyExamAPI = (params: { courseId: string, examStatus: number }) => {
  return instance.get<ResponseData<MyExam[]>>('/learn/exam/myExam', { params })
}
//根据id获取考试基本信息
export const getByIdAPI = (examId: string) => {
  return instance.get<ResponseData<Exam>>('/learn/exam/getById', { params: { examId } })
}
//进入考试，获取考试数据
export const doExamAPI = (recordId: string, examId: string) => {
  return instance.get<ResponseData<DoExam>>('/learn/exam/doExam', { params: { recordId, examId } })
}
//尝试获取考试资格
export const tryExamAPI = (examId: string, courseId: string) => {
  return instance.get<ResponseData<string>>('/learn/exam/tryExam', { params: { examId, courseId } })
}
//暂时保存考试答题内容
export const saveExamAPI = (answers: { queId: string, answer?: string }[], recordId: string) => {
  return instance.post<ResponseData<string>>('/learn/exam/save', answers, { params: { recordId } })
}
//提交考试
export const submitExamAPI = (answers: { queId: string, answer?: string }[], recordId: string) => {
  return instance.post<ResponseData<string>>('/learn/exam/submit', answers, { params: { recordId } })
}
//查询考试详情
export const getExamDetailAPI = (examId: string, recordId?: string) => {
  return instance.get<ResponseData<ViewExam>>('/learn/exam/viewExam', { params: { examId, recordId } })
}
//查询我的考试记录
export const getMyExamRecordAPI = (examId: string) => {
  return instance.get<ResponseData<ExamRecord[]>>('/learn/examRecords/myExamRecord', { params: { examId } })
}