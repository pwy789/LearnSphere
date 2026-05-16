
import instance from "@/utils/http";
import type {AllCategory, MainCategory, SubCategory} from "@/types/Category";
import type { ResponseData } from "@/types/Common";
//获取所有主分类
export const getAllMainCategoryAPI=()=>{
  return instance.get<ResponseData<MainCategory[]>>('/course/category/main/list')
}
//添加主分类
export const addCategoryAPI=(data:{name:string,status:0|1})=>{
  return instance.post('/course/category/main/add',data)
}
//添加子分类
export const addSubCategoryAPI=(data:{name:string,status:0|1,categoryId:number})=>{
  return instance.post('/course/category/sub/add',data)
}
//获取指定主分类下的子分类
export const getCurMainCategorySubCategoryAPI=(categoryId:string)=>{
  return instance.get<ResponseData<SubCategory[]>>(`/course/category/sub/${categoryId}`)
}
//删除某一主分类
export const delCategoryByIdAPI=(categoryId:number)=>{
  return instance.delete(`/course/category/main/${categoryId}`)
}
//删除某一子分类
export const delSubCategoryByIdAPI=(subCategoryId:number)=>{
  return instance.delete(`/course/category/sub/${subCategoryId}`)
}
//修改某一主分类
export const updateCategoryAPI=(data:MainCategory)=>{
  return instance.put(`/course/category/main/change`,data)

}
//修改某一子分类
export const updateSubCategoryAPI=(data:SubCategory)=>{
  return instance.put(`/course/category/sub/change`,data)
}
// 获取所有分类
export const getAllCategoryAPI=()=>{
  return instance.get<ResponseData<AllCategory[]>>('/course/category/main/all')
}