import type { Exam, ExamRecord } from "./Exam"
//考试基本信息图表
export type ExamBaseEcharts = {
  exam: Exam,
  queTypeItems: {
    type: string,
    count: number,
    total: number
  }[]
}
//我的考试记录信息图表
export type MyExamRecordsEcharts = {
  records: ExamRecord[],
  queTypes: string[],
  queTypeGetScore: {
    recordName: string,
    scores: number[]
  }[]
}