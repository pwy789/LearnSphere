//搜索考试条件
export type searchExamCondition = { teacherId: string, courseId: string, status: number, topic: string }
//考试信息
export type ExamVo = {
  id: string,
  topic: string,
  courseName: string,
  coverUrl: string
  courseId: string,
  teacherId: number,
  teacherName: string,
  total: number,
  passingScore: number,
  status: number,
  attemptLimit: number,
  isOrder: boolean,
  reason: string,
  duration: number,
  startTime: string,
  endTime: string,
  createTime: string,
  updateTime: string,
}
interface AQuestion {
  metadata: any,
  queBase: QueBase,
  sortOrder: number
}
interface QuestionCate {
  type: string,
  questions: AQuestion[]
}
export type ExamDetail = {
  examBase: ExamVo,
  questionList: QuestionCate[]
}