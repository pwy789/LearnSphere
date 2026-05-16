//响应结果类型
export type ResponseData<T> = {
  code: number,
  data: T,
  message: string
}
//分页结果类型
export type PageResult<T> = {
  total: number,
  data: T
}
// 分页查询类型
export type PageQuery<T> = {
  page: number,
  pageSize: number,
  condition: T
}