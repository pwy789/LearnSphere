import type { PageResult, ResponseData } from "@/types/Common";
import type { Course, CourseTeacherOutline, SearchCourseConditon } from "@/types/Course";
import instance from "@/utils/http";

// 分页获取课程
export const getCourseListAPI = (condition: SearchCourseConditon) => {
  return instance.post<ResponseData<PageResult<CourseTeacherOutline>>>('/course/admin/search', condition)
}
// 根据课程id获取课程数据
export const getCourseByIdAPI = (id: string) => {
  return instance.get<ResponseData<CourseTeacherOutline>>(`/course/getById/${id}`)
}
// 课程审核不通过
export const setCourseRejectAPI = (id: string, reason: string) => {
  return instance.put<ResponseData<string>>(`/course/reject/${id}`, {}, { params: { reason } })
}
// 通过审核
export const setCoursePassAPI = (id: string) => {
  return instance.put(`/course/pass/${id}`)
}
// 下架课程
export const setCourseStopSaleAPI = (id: string) => {
  return instance.put(`/course/stopSale/${id}`)
}
// 按课程名称模糊查找
export const getCourseLikeQueryAPI = (name: string) => {
  return instance.get<ResponseData<Course[]>>('/course/likeQuery', { params: { name } })
}
//根据子分类获取其下课程
export const getCourseListBySubCategoryAPI = (subId: string) => {
  return instance.get<ResponseData<Course[]>>('/course/getCourseListBySubId', { params: { subId } })
}