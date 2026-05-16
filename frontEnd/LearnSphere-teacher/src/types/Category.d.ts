//所有状态为启用的课程分类类型

export type categoryEnable={
  mainId:string,
  mainName:string,
  subs:subItem[]
}
// 子分类项
interface subItem{
  subId:string,
  subName:string
}