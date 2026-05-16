import { ref } from 'vue'
import { defineStore } from 'pinia'
import type { DoubleToken } from '@/types/User'
import instance from '@/utils/http'
import type { ResponseData } from '@/types/Common'
export const useUserStore = defineStore('admin', () => {
  const tokens = ref<DoubleToken>()
  //赋值token
  const setTokens = (val: DoubleToken) => {
    tokens.value = val
  }
  //清除token
  const clearTokens = () => {
    tokens.value = undefined
    localStorage.removeItem('admin')
  }
  const refreshToken = async () => {
    const refreshToken = tokens.value?.refreshToken
    const res = await instance.post<ResponseData<string>>('/user/auth/refresh/admin', { refreshToken })
    const newAccessToken = res.data.data
    tokens.value!.accessToken = newAccessToken
    return newAccessToken
  }
  return { tokens, setTokens, clearTokens, refreshToken }
}, { persist: true })
