//登录二维码的base64值以及唯一标识
export interface LoginQrCode {
  qrcodeBase64: string;
  qrcodeId: string;
}
//用户注册类型
export interface RegisterType {
  phone: string;
  password: string;
  qqEmail: string;
  captcha: string
}
//学生个人基本信息
export type PersonInfo = {
  nickname: string,
  avatar: string,
  gender: string,
  phone: string,
  qqEmail: string,
  introduction: string,
  bindWeChat: boolean
}
// 教师类型
export type TeacherInfo = {
  id: string,
  name: string,
  phone: string,
  password?: string,
  avatar: string,
  school: string,
  introduction: string,
  entryTime: string,
  gender: 0 | 1
}
//教师基本信息类型
export type TeacherBaseInfo = {
  id: string,
  name: string,
  avatar: string,
  school: string
}
//热门教师
export type TeacherHot = {
  id: string,
  name: string,
  avatar: string,
  school: string
  introduction: string
  gender: number
}
interface DetailCourses {
  id: string,
  name: string,
  coverUrl: string, //课程封面
  price: number,
  joinNumber: number, //课程参与人数
  remarkCount: number, //课程评价数量
  startTime: string //课程开课时间  
}
//教师详情页展示数据类型
export type TeacherDetailData = {
  teacher: TeacherHot, //教师的基本信息
  courses: DetailCourses[]
}
//学生详情页展示数据类型
export type StudentDetailData = {
  id: string,
  nickname: string,
  avatar: string,
  introduction: string,
  gender: number,
}
// 双token
export type DoubleToken = {
  accessToken: string,
  refreshToken: string
}
// 用户登录类型
export type UserLoginType = {
  account?: string,
  password?: string,
  qqEmail?: string,
  captcha?: string,
  loginType: "account" | "qqEmail",
  loginRole: "student" | "teacher" | "admin"
}