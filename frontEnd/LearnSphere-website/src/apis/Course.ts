import type { PageResult, ResponseData } from "@/types/Common";
import type { AutoComplete, CoourseSearchResult, CourseDetail, CourseInIndex, CourseSearchCondition, CourseTeacherOutline, FineCourse, myCourse, MyCourseDetail, RemarkShow, SearchCondition, SendCommentParams } from "@/types/Course";
import instance from "@/utils/http";
//条件检索课程
export const conditionSearchCourseAPI=(condition:SearchCondition)=>{
  return instance.post<ResponseData<PageResult<CourseInIndex>>>('/search/course/classification',condition)
}
//获取课程详情
export const getCourseDetailAPI=(courseId:string)=>{
   return instance.get<ResponseData<CourseDetail>>(`/course/detail/${courseId}`)
}
//获取课程的老师,大纲等信息
export const getCourseInfoAPI=(id:string)=>{
  return instance.get<ResponseData<CourseTeacherOutline>>(`/course/getById/${id}`)
}
//搜索自动补全
export const searchAutoCompleteAPI=(keyword:string)=>{
  return instance.get<ResponseData<AutoComplete[]>>(`/search/course/autoComplete?keyword=${keyword}`)
}
//根据关键词搜索课程
export const searchCourseConditionAPI=(condition:CourseSearchCondition)=>{ 
  return instance.post<ResponseData<CoourseSearchResult>>(`/search/course/condition`,condition)
}
//将课程添加至库中
export const addCourseToWarehouseAPI=(courseId:string)=>{
  return instance.post(`/learn/myCourse/add/${courseId}`)
}
//课程详情页中按钮枚举,根据不同的枚举渲染不同的样式以及点击事件
enum BtnStyleEnum{
  notStart='notStart',
  free='free',
  alreadyOwned='alreadyOwned',
  buyNow='buyNow'
}
//获取某个课程对于该用户的状态
export const getCourseStatusForUserAPI=(courseId:string)=>{
  return instance.post<ResponseData<BtnStyleEnum>>(`/learn/myCourse/status/${courseId}`)
}

//获取我的课程
export const getMyCourseAPI=(option:{page:number,pageSize:number,search:string})=>{
  return instance.get<ResponseData<PageResult<myCourse>>>(`/learn/myCourse?page=${option.page}&pageSize=${option.pageSize}&search=${option.search}`)
}
//获取我的课程详情
export const getMyCourseDetailAPI=(courseId:string)=>{
  return instance.get<ResponseData<MyCourseDetail>>(`/learn/myCourse/detail/${courseId}`)
}

//获取课程的观看进度
export const getCourseProgressAPI=(courseId:string)=>{
  return instance.get<ResponseData<{curChapterId:string,curSectionId:string,progress:number}>>(`/learn/myCourse/progress/${courseId}`)
}
//发送评论
export const sendRemarkAPI=(params:SendCommentParams)=>{
  return instance.post('/course/remark/send',params)
}
//分页获取根评论
export const getRootRemarkAPI=(params:{page:number,pageSize:number,courseId:string})=>{
  return instance.post<ResponseData<PageResult<RemarkShow>>>('/course/remark/list',params)
}
//分页获取子级回复
export const getReliedListAPI=(params:{courseId:string,commentId:string,index:number,size:number})=>{
  return instance.post<ResponseData<PageResult<RemarkShow>>>('/course/remark/replyList',params)
}
//获取课程星级
export const getCourseStarAPI=(courseId:string)=>{
  return instance.get<ResponseData<number>>(`/course/remark/star/${courseId}`)
}
// 获取精选课程
export const getFineCourseAPI=()=>{
  return instance.get<ResponseData<FineCourse[]>>('/course/fine')
}