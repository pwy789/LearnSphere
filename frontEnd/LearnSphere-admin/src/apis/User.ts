import type { PageResult, ResponseData } from "@/types/Common";
import type { UserLoginType, DoubleToken, StudentInfo, TeacherInfo } from "@/types/User";
import instance from "@/utils/http";
//管理员登录
export const userLoginAPI = (form: UserLoginType) => {
  return instance.post<ResponseData<DoubleToken>>('/user/login', form)
}
//获取登录验证码
export const getLoginCaptchaAPI = (qqEmail: string) => {
  return instance.get<ResponseData<string>>('/user/admin/sendCaptcha', { params: { qqEmail } })
}

// 根据名称查询老师
export const getTeacherByNameAPI = (name: string) => {
  return instance.get<ResponseData<TeacherInfo[]>>('/user/admin/teacher/searchByName', { params: { name } })
}
// 分页查询教师
export const getTeacherByConditionAPI = (request: { page: number, pageSize: number, condition?: { teacherName?: string, school?: string } }) => {
  return instance.post<ResponseData<PageResult<TeacherInfo>>>('/user/teacher/list', request)
}
// 更新教师信息
export const updateTeacherAPI = (data: TeacherInfo) => {
  return instance.put('/user/teacher/update', data)
}
// 添加老师
export const addTeacherAPI = (data: TeacherInfo) => {
  return instance.post('/user/teacher/add', data)
}
//分页查询学生
export const getStudentByConditionAPI = (request: { page: number, pageSize: number, condition?: { nickname?: string, phone?: string, startDate?: string, endDate?: string } }) => {
  return instance.post<ResponseData<PageResult<StudentInfo>>>('/user/student/list', request)
}

// 更新学生信息
export const updateStudentAPI = (data: StudentInfo) => {
  return instance.put('/user/student/updateByAdmin', data)
}
// 添加学生
export const addStudentAPI = (data: StudentInfo) => {
  return instance.post('/user/student/add', data)
}