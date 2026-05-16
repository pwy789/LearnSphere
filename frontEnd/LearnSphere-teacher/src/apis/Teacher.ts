import instance from "@/utils/http";
import type { ResponseData } from "../types/Common";
import type { DoubleToken, UserInfo, UserLoginType } from "../types/Teacher";

//登录
export const LoginAPI = (form: UserLoginType) => {
  return instance.post<ResponseData<DoubleToken>>('/user/login', form)
}
//获取个人信息
export const getPersonInfoAPI = () => {
  return instance.get<ResponseData<UserInfo>>('/user/teacher/info')
}
