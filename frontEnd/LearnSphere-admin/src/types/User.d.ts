// 用户登录类型
export type UserLoginType = {
  account?: string,
  password?: string,
  qqEmail?: string,
  captcha?: string,
  loginType: "account" | "qqEmail",
  loginRole: "student" | "teacher" | "admin"
}
// accessToken和refreshToken
export type DoubleToken = {
  accessToken: string,
  refreshToken: string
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
// 学生类型
export type StudentInfo = {
  id: string,
  nickname: string,
  phone: string,
  avatar: string,
  qqEmail: string,
  password?: string,
  introduction: string,
  registerTime: string,
  gender: 0 | 1,
  openid?: string
}