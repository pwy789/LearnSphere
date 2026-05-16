import type { ResponseData } from "@/types/Common"
import type { ExamBaseEcharts, MyExamRecordsEcharts } from "@/types/Echarts-use"
import instance from "@/utils/http"

//获取考试的基本信息图标信息
export const getExamBaseEchartsAPI = (examId: string) => {
  return instance.get<ResponseData<ExamBaseEcharts>>('/learn/exam/echarts/examBase', { params: { examId } })
}
//获取考试记录的图表信息
export const getExamRecordEchartsAPI = (examId: string) => {
  return instance.get<ResponseData<MyExamRecordsEcharts>>('/learn/exam/echarts/myExamRecord', { params: { examId } })
}