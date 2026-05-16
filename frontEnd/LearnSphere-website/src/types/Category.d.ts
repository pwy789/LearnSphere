//分类类型
export type Category={
  mainId:string,
  mainName:string,
  subs:SubItem[]
}

interface SubItem{
  subId:string,
  subName:string
}