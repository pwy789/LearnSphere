export type UserInfo = {
  name: string,
  avatar: string,
  school: string,
  introduction: string
  gender: number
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