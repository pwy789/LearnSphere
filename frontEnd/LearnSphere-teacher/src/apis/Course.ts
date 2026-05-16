import type { PageResult, ResponseData } from "@/types/Common"
import type { CourseInfo, CourseSave, DraftBaseInfo, DraftOutlineInfo, DraftUpdate } from "@/types/Course"
import instance from "@/utils/http"

//新增课程至草稿箱
export const saveCourseToDraftAPI = (data: CourseSave) => {
  return instance({
    url: '/course/save',
    method: 'post',
    data
  })
}
// 上传课程封面
export const uploadCourseCoverAPI = (data: FormData, theme: string) => {
  return instance<ResponseData<string>>({
    url: '/media/upload/cover',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    data,
    params: {
      theme
    }

  })
}

// 根据参数查询草稿
export const SearchDraftListAPI = (condition: { page: number, pageSize: number, name: string, subCategoryId: string }) => {
  return instance<ResponseData<PageResult<DraftBaseInfo[]>>>({
    url: '/course/draft/search',
    data: condition,
    method: 'POST'
  })
}
//获取草稿的大纲数据
export const getDraftOutlineAPI = (id: string) => {
  return instance<ResponseData<DraftOutlineInfo[]>>({
    url: '/course/outline',
    params: {
      id
    }
  })
}
//修改草稿
export const updateDraftAPI = (data: DraftUpdate) => {
  return instance.put('/course/update', data)
}
// 删除草稿
export const deleteDraftAPI = (id: string) => {
  return instance.delete(`/course/${id}`)
}

//根据条件查询课程
export const getCourseConditionAPI = (data: { page: number, pageSize: number, name: string, subCategoryId?: string, status: number, field?: string, sort?: 'desc' | 'asc' }) => {
  return instance<ResponseData<PageResult<CourseInfo[]>>>({
    url: '/course/teacherSearch',
    data,
    method: 'post'
  })
}
// 修改课程状态为草稿
export const updateCourseStatusToDraftAPI = (id: string) => {
  return instance.put(`/course/toDraft/${id}`)
}
// 修改课程状态为审核中
export const updateCourseStatusToUnderReview = (id: string) => {
  return instance.put(`/course/toUnderReview/${id}`)
}
// 发布课程
export const publishCourseAPI = (id: string) => {
  return instance.put(`/course/publish/${id}`)
}
//获取我的所有已发布课程
export const getCourseListAPI = () => {
  return instance.get<ResponseData<{ name: string, id: string }[]>>('/course/publishedList')
}
//获取指定课程最近3天的参与人数
export const getCourseJoinNumberRecentlyAPI = (courseId: string) => {
  return instance.get<ResponseData<{ date: string, count: number }[]>>('/learn/myCourse/echarts/recently/joinNumber', { params: { courseId } })
}
//获取指定课程最近3天的评论人数
export const getCourseRemarkNumberRecentlyAPI = (courseId: string) => {
  return instance.get<ResponseData<{ date: string, count: number }[]>>('/course/echarts/recently/remarkCount', { params: { courseId } })
}