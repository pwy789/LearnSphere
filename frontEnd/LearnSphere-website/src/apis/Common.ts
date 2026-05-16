import type { ResponseData } from "@/types/Common"
import instance from "@/utils/http"

//上传图片
export const uploadFileAPI=(file:FormData,theme:string)=>{
  return instance.post<ResponseData<string>>('/media/upload/cover',file,{params:{theme},headers:{'Content-Type':'multipart/form-data'}})
}