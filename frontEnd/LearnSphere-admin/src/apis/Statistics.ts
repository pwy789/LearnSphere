import type { ResponseData } from "@/types/Common"
import type { SysCategoryStatisticsType, SysExamStatisticsType, SysHotCourseStatisticsType, SysUserStatisticsType, SysWeekIncomeStatisticsType } from "@/types/Statistics"
import instance from "@/utils/http"
//获取系统用户
export const getSysUserStatisticsAPI = () => {
  return instance.get<ResponseData<SysUserStatisticsType>>("/user/userStatistics/sysUsers")
}
//获取系统考试
export const getSysExamStatisticsAPI = () => {
  return instance.get<ResponseData<SysExamStatisticsType>>("/learn/examStatistics/sysExams")
}
//获取课程分类
export const getSysCategoryStatisticsAPI = () => {
  return instance.get<ResponseData<SysCategoryStatisticsType>>("/course/courseStatistics/sysCategory")
}
//获取热门课程
export const getSysHotCoursesStatisticsAPI = () => {
  return instance.get<ResponseData<SysHotCourseStatisticsType[]>>("/course/courseStatistics/sysHotCourses")
}
//获取本周收益
export const getSysWeekIncomeStatisticsAPI = () => {
  return instance.get<ResponseData<SysWeekIncomeStatisticsType>>("/order/orderStatistics/sysWeekIncome")
}

//获取今日收益
export const getSysTodayIncomeStatisticsAPI = () => {
  return instance.get<ResponseData<number>>("/order/orderStatistics/todayIncome")
}
//关闭sse连接
export const closeSseConnectAPI = () => {
  return instance.post("/order/orderStatistics/sse-close")
}

