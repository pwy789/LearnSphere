import type { Category } from "@/types/Category"
import type { ResponseData } from "@/types/Common"
import instance from "@/utils/http"

//获取所有的启用分类数据
export const getAllEnableCategoryAPI=()=>{ 

  return instance.get<ResponseData<Category[]>>('/course/category/main/enable')
}