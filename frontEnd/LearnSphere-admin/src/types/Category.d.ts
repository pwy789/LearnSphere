//主分类
export type MainCategory={
  id:number,
  name:string
  status:0|1
}
//子分类
export type SubCategory={
  id:number,
  name:string,
  categoryId:number,
  status:0|1|string
}

export type AllCategory={
  mainId:string,
  mainName:string,
  subs:subItem[]
}
// 子分类项
interface subItem{
  subId:string,
  subName:string
}