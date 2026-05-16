import type { enableFileType, VectorDoc } from "@/types/Ai"
import type { ResponseData,PageQuery,PageResult } from "@/types/Common"
import instance from "@/utils/http"
//上传文件到向量数据库
export const uploadVectorFileAPI=(file:FormData)=>{
   return instance.post('/ai/vectorDoc/upload',file,{headers:{'Content-Type':'multipart/form-data'}})
}
//获取指定类型的文件
export const getVectorFileAPI=(params:PageQuery<{search:string,sort:'asc'|'desc',type:enableFileType}>)=>{
   return instance.post<ResponseData<PageResult<VectorDoc>>>('/ai/vectorDoc/list',params)
}
//批量删除文件
export const batchDelVectorFileAPI=(ids:string[])=>{
   return instance.delete('/ai/vectorDoc/delete',{data:ids})
}