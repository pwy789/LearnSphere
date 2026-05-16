// 上传教师头像

import type { ResponseData } from "@/types/Common"
import instance from "@/utils/http"

export const uploadAvatarAPI = (file: FormData, theme: string) => {

  return instance.post<ResponseData<string>>('/media/upload/cover', file, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
    params: {
      theme
    }
  })
}