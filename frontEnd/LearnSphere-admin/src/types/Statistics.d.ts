//系统用户
export type SysUserStatisticsType = {
  total: number,
  teacher: number,
  student: number,
  admin: number
}
//系统考试
export type SysExamStatisticsType = {
  total: number,
  todayExams: number,
  "3": number,
  "4": number,
  "5": number
}
//课程分类
export type SysCategoryStatisticsType = {
  name: string,
  count: number
}
//热门课程
export type SysHotCourseStatisticsType = {
  name: string,
  joinNumber: number,
  remarkCount: number
}
//本周收益
export type SysWeekIncomeStatisticsType = {
  theDay: string,
  totalAmount: number
}
//实时订单类型
export type OrderEventType = {
  orderNo: string,
  orderId: string,
  userId: string,
  userName: string,
  courseId: string,
  courseName: string,
  price: number,
  operation: OrderOperationType
}
export type OrderOperationType = "支付完成" | "订单生成" | "订单退款" | "取消订单"