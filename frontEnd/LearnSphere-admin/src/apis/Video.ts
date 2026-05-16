//根据videoId获取视频url

import type { ResponseData } from "@/types/Common"
import instance from "@/utils/http"

export const getVideoUrlBySectionIdAPI=(sectionId:string)=>{
  return instance.get<ResponseData<string>>(`/media/video?sectionId=${sectionId}`)
}