import type { categoryEnable } from "@/types/Category"
import instance from "@/utils/http"
import type {ResponseData} from "@/types/Common"
//获取所有状态为启用的分类
export const getCategoryEnableAPI=()=>{
  return instance.get<ResponseData<categoryEnable[]>>('/course/category/main/enable')
}