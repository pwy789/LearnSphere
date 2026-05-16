import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { DoubleToken, UserInfo } from '../types/Teacher'
import instance from '@/utils/http'
import type { ResponseData } from '@/types/Common'

export const useTeacherStore = defineStore('teacher', () => {
  const doubleToken = ref<DoubleToken>()

  const userInfo = ref<UserInfo>()
  //  设置token
  const setToken = (val: DoubleToken) => {
    doubleToken.value = val

  }
  //设置个人信息
  const setUserInfo = (data: UserInfo) => {
    userInfo.value = data
  }
  // 清除token
  const clearToken = () => {
    doubleToken.value = undefined
    localStorage.removeItem('teacher')
  }
  // 刷新token方法
  const refreshToken = async () => {

    const res = await instance.post<ResponseData<string>>('/user/auth/refresh/teacher', { refreshToken: doubleToken.value?.refreshToken })
    const newAccressToken = res.data.data
    doubleToken.value!.accessToken = newAccressToken
    return newAccressToken

  }


  return { doubleToken, setToken, userInfo, setUserInfo, refreshToken, clearToken }
}, {
  persist: true
})
