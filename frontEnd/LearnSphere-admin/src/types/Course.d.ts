import type { TeacherInfo } from "./User"

export type SearchCourseConditon={
  name:string,
  subCategoryId:string,
  teacherId:string,
  page:number,
  pageSize:number,
  status?:number,
  field?:string,
  sort?:'asc'|'desc'
}
// 课程完整类型
export type Course={
  id:string,
  name:string,
  subCategoryId:string,
  overview:string,
  preKnowledge:string,
  coverUrl:string,
  reason?:string,
  price:number,
  startTime:string,
  createTime:string,
  updateTime:string,
  teacherId:number,
  status:number
}
export type Outline={
  chapterId:string,
  chapterTitle:string,
  isExpand?:boolean,
  sections:{
    sectionId:string,
    sectionTitle:string,
    videoId:string,
    videoName:string
  }[]
}

// 课程教师及其大纲信息类型
export type CourseTeacherOutline= Course &{
   mainCategoryId:string,
   teacherInfo:TeacherInfo,
   outline:Outline[]
}