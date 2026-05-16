//题目选型类型
export type QuestionType = 'singleChoice' | 'multipleChoice' | 'judge' | 'fill' | 'shortAnswer' | 'wordProblem'

//添加一个题目的参数
export type QuestionOptions = {
  id?: string
  content: string,
  questionType: QuestionType,
  score: number,
  questionUrl?: string,
  answerUrl?: string,
  choiceOptions?: ChoiceOptions[]
  answer: any
  analysis?: string,
  courseId: string
}
//单/多选题选项类型
export type ChoiceOptions = {
  id?: string
  content: string //选项内容,
  isCorrect: boolean //是否是正确答案
}
//查询某个课程下的题库参数
export type QueryQuestionParams = {
  courseId: string,
  questionContent: string,
  questionType: string,
  sortRule?: {
    field: string,
    sort: 'desc' | 'asc'
  }
}
//查询出的题目参数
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
// 添加一个考试需要的参数
export type addExam = {
  courseId: string,
  topic: string,
  questionIds: string[],
  passingScore: number,
  duration: number,
  isOrder: boolean
  maxAttempt?: number,
  startTime: string,
  endTime: string
}
//查询我的考试参数
export type QueryExamParams = {
  courseId?: string,
  status?: string,
  topic?: string,
  sortRule?: {
    field: string,
    sort: 'desc' | 'asc'
  }
}
//数据库实体Exam类型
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
//查询出的考试参数
export type ExamVo = {
  id: string,
  topic: string,
  courseName: string,
  courseId: string,
  total: string,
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
//试卷下的全部题目类型
export type ExamDetail = {
  examBase: Exam,
  questionList: QuestionCate[]
}
//考试页面下的操作动作
export type ExamAction = 'VIEW' | 'REVIEW' | 'PUBLISH' | 'STATISTICS' | null

export type ExamRecordsVo = {
  id: string,
  examId: string,
  answerer: string,
  status: number,
  score?: number,
  startTime: Date,
  submitTime: Date
}
//阅卷题库类型
export type ReadOver = QueBase & {
  speak?: string,
  sortOrder: number,
  getScore?: number, //得分
  speakId: string //回答id
}