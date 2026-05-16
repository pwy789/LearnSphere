import instance from "@/utils/http"
import type { PageResult, ResponseData } from "@/types/Common"
import type { DoubleToken, LoginQrCode, PersonInfo, RegisterType, StudentDetailData, TeacherDetailData, TeacherHot, UserLoginType } from "@/types/User"
import type { CourseDetail } from "@/types/Course"

//获取数字验证码
export const getCaptchaAPI = (qqEmail: string) => {
  return instance.get('/user/student/sendCaptcha', { params: { qqEmail } })
}
//注册
export const registryAPI = (condition: RegisterType) => {
  return instance.post<ResponseData<DoubleToken>>('/user/student/registry', condition)
}
//登录(邮箱或者手机号登录)
export const accountLoginAPI = (condition: UserLoginType) => {
  return instance.post<ResponseData<DoubleToken>>('/user/login', condition)
}

// 获取登录二维码
export const getLoginQrCodeAPI = () => {
  return instance.get<ResponseData<LoginQrCode>>('/user/wxLogin/getQrCode')
}
//获取个人信息
export const getUserInfoAPI = () => {
  return instance.get<ResponseData<PersonInfo>>('/user/student/info')
}
// 修改个人基本信息
export const updatePersonInfoAPI = (info: PersonInfo) => {
  return instance.put('/user/student/update', info)
}
// 修改用户头像
export const updateAvatarAPI = (avatar: string) => {
  return instance.put('/user/student/avatar', '', { params: { avatar } })
}
//修改密码
export const updatePasswordAPI = (passwordForm: { oldPassword: string, newPassword: string }) => {
  return instance.put('/user/student/password', passwordForm)
}
//绑定微信(获取二维码及其唯一标识)
export const bindWeChatGetQrCodeAPI = () => {
  return instance.get<ResponseData<LoginQrCode>>('/user/student/wxBind/getQrCode')
}
//将微信昵称、头像、性别等信息作用到该账户
export const bindWeChatInfoAPI = () => {
  return instance.put('/user/student/wxBind/info')
}
//获取热门教师信息
export const getHotTeacherAPI = () => {
  return instance.get<ResponseData<TeacherHot[]>>('/user/teacher/hot')
}
//获取教师详情信息
export const getTeacherDetailAPI = (teacherId: string) => {
  return instance.get<ResponseData<TeacherDetailData>>(`/user/teacher/detail/${teacherId}`)
}
//获取学生详情信息
export const getStudentDetailAPI = (userId: string) => {
  return instance.get<ResponseData<StudentDetailData>>('/user/student/detail', {
    params: { userId }
  })
}
//学生详情页下分页获取该学生的课程
export const getStudentCourseAPI = (params: { page: number, pageSize: number, userId: string }) => {
  return instance.post<ResponseData<PageResult<CourseDetail>>>('/learn/myCourse/detailList', params)
}
