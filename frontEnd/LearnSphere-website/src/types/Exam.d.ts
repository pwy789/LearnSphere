//题目选型类型
export type QuestionType = 'singleChoice' | 'multipleChoice' | 'judge' | 'fill' | 'shortAnswer' | 'wordProblem'
//考试类型
export type Exam = {
  id: string,
  teacherId: string,
  courseId: string,
  topic: string,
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
  updateTime: string
}
//考试记录类型
export type ExamRecord = {
  id: string,
  examId: string,
  userId: string,
  score: number,
  status: number,
  startTime: string,
  submitTime: string
}
export type QueBase = {
  id: string,
  content: string,
  questionType: QuestionType,
  score: number,
  questionUrl?: string,
  answerUrl?: string,
  answer: string
  analysis?: string,
  courseId: string,
  createTime: string,
  updateTime: string,
}
interface AQuestion {
  metadata: any,
  queBase: QueBase,
  sortOrder: number
}
interface QuestionCate {
  type: QuestionType,
  questions: AQuestion[]
}
//试卷下的全部题目类型
export type ExamDetail = {
  examBase: Exam,
  questionList: QuestionCate[]
}
//我的考试
export type MyExam = {
  exam: Exam,
  records: ExamRecord[]
}
export type DoExam = {
  examBase: Exam,
  questionList: {
    type: QuestionType,
    questions: {
      id: string,
      content: string,
      questionType: QuestionType,
      questionUrl: string,
      score: number,
      sortOrder: number,
      speak: string,
      metadata?: any,

    }[]
  }[],
  startTime: Date //考试记录开始时间
}
//我的考试页操作类型
export type MyExamAction = 'detail' | 'statistics'

export type ViewExam = {
  examBase: Exam,
  questionList: {
    type: QuestionType,
    questions: {
      id: string,
      analysis?: string,
      answer: string,
      answerUrl?: string,
      content: string,
      getScore?: number,
      metadata?: any,
      questionType: QuestionType,
      questionUrl?: string,
      score: number,
      sortOrder: number,
      speak?: string
    }[]
  }[],
  record: ExamRecord
}