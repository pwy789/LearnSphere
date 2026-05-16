import type { TeacherBaseInfo, TeacherInfo } from "./User"
// 课程页检索课程条件类型
export interface SearchCondition {
  condition: {
    sorts: {
      field: string,
      order: 'asc' | 'desc' | ''
    }[],
    mainCategoryId: string,
    subCategoryId?: string
  },
  page: number,
  pageSize: number,
  total: number
}
//检索出来的课程类型
export interface CourseInIndex {
  id: string,
  name: string,
  mainCategoryId: string,
  subCategoryId: string,
  coverUrl: string,
  joinNumber: number,
  overview: string,
  teacherId: string,
  avatar: string
  teacherName: string,
  school: string,
  price: number
  startTime: string,
  createTime: string
}
//课程详情类型
export interface CourseDetail {
  id: string,
  name: string,
  mainCategoryId: string,
  subCategoryId: string,
  overview: string,
  preKnowledge: string,
  coverUrl: string,
  price: number,
  startTime: string,
  joinNumber: number,
  remarkCount: number
  teacherId: number,
  teacherName: string,
  school: string,
  avatar: string,
  outlines: {
    chapterTitle: string,
    sectionTitles: string[]
  }[]
}
//课程自动补全类型(课程id和课程名字)
export type AutoComplete = {
  id: string,
  courseName: string
}
//课程搜索页检索课程条件类型
export interface CourseSearchCondition {
  page: number,
  pageSize: number,
  condition: {
    keyword: string
    stage: '0' | '1' | '2' //课程阶段 0:查看全部 1:查看正在进行的 2:查看即将开始的
  }
}
//课程搜索页检索课程结果类型
export interface CoourseSearchResult {
  data: {
    courses: CourseInIndex[]
    teachers: TeacherBaseInfo[]
  }[],
  total: number
}

export type Outline = {
  chapterId: string,
  chapterTitle: string,
  isExpand?: boolean,
  sections: {
    sectionId: string,
    sectionTitle: string,
    videoId: string,
    videoName: string
  }[]
}
export type Course = {
  id: string,
  name: string,
  subCategoryId: string,
  overview: string,
  preKnowledge: string,
  coverUrl: string,
  reason?: string,
  price: number,
  startTime: string,
  createTime: string,
  updateTime: string,
  teacherId: number,
  status: number
}
// 课程教师及其大纲信息类型
export type CourseTeacherOutline = Course & {
  mainCategoryId: string,
  teacherInfo: TeacherInfo,
  outline: Outline[]
}

interface StudyProgress {
  curChapterTitle: string,
  curSectionTitle: string,
  curViewSection: number,
  sectionTotal: number
}
//我的课程页课程信息类型
export type myCourse = {
  id: string,
  name: string,
  coverUrl: string,
  startTime: string,
  teacherName: string
  progress: StudyProgress
}
// 我的课程详情信息类型
export type MyCourseDetail = {
  id: string,
  name: string,
  mainCategoryName: string
  subCategoryName: string
  coverUrl: string
  teacherName: string
  videoProgress: number
  lastLearnTime: string,
  outlines: {
    chapterTitle: string,
    sectionTitles: string[]
  }[]
  studyProgress: StudyProgress
}
//评论参数
export type CommentParams = {
  content: string,
  files: UploadFile[],
  replyUserName?: string,
  replyCommentId?: string,
  star: number
}
type UploadFile = {
  file: File,
  url: string,
  name: string
}
//发送评论需要的参数
export type SendCommentParams = {
  courseId: string,
  content: string, //回复内容
  files: string[], //文件url
  star: number, //星级
  replyCommentId?: string,//被回复评论id
}
//页面展示评论的类型
export type RemarkShow = {
  id: string,
  user: {
    id: string,
    nickname: string,
    avatar: string
  },
  repliedUser?: {
    id: string,
    nickname: string,
    avatar: string
  }
  content: string,
  files: string[],
  commentTime: string,
  count: number,
  star: number,
  curReplyCount: number, //当前根评论下展示的回复数量
  replyList?: RemarkShow[]
}
// 精选课程
export interface FineCourse {
  id: string,
  name: string,
  coverUrl: string,
  mainCategoryName: string,
  subCategoryName: string
}