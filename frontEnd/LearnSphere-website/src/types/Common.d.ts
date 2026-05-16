export interface ResponseData<T> {
  code: number,
  message: string,
  data: T
}

//分页结果类型
export interface PageResult<T> {
  total: number,
  data: T[]
}

//分页查询类型
export interface PageQuery<T> {
  page: number,
  pageSize: number,
  condition: T
}