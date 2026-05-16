
import type { ResponseData } from '@/types/Common'
import type { DoubleToken, PersonInfo } from '@/types/User'
import instance from '@/utils/http'
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('student', () => {
     const doubleToken = ref<DoubleToken>()

     const personInfo = ref<PersonInfo>()
     const setToken = (val: DoubleToken) => {
          doubleToken.value = val
     }
     const setAccessToken = (val: string) => {
          if (!doubleToken.value) {
               doubleToken.value = {} as DoubleToken
          }
          doubleToken.value.accessToken = val
     }
     const setRefreshToken = (val: string) => {
          if (!doubleToken.value) {
               doubleToken.value = {} as DoubleToken
          }
          doubleToken.value.refreshToken = val
     }
     function clearToken() {
          doubleToken.value = undefined
     }
     function setPersonInfo(val: PersonInfo) { personInfo.value = val }

     function removeUserInfo() {
          personInfo.value = undefined
          doubleToken.value = undefined
          localStorage.removeItem('student')
     }
     const refreshToken = async (refreshToken: string) => {
          const newToken = (await instance.post<ResponseData<string>>('/user/auth/refresh/student', { refreshToken })).data.data
          if (doubleToken.value) doubleToken.value.accessToken = newToken
          return newToken
     }
     return { doubleToken, setToken, clearToken, personInfo, setPersonInfo, removeUserInfo, setAccessToken, setRefreshToken, refreshToken }
},
     {
          persist: true
     })
