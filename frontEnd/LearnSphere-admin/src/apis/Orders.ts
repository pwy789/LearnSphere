import type { PageQuery, PageResult, ResponseData } from "@/types/Common";
import type { OrderManageType } from "@/types/Order";
import instance from "@/utils/http";

//条件查询订单
export const queryOrderListAPI = (params: PageQuery<{ status?: string, subCategoryId?: string, courseId?: string, startTime?: string, endTime?: string, studentPhone?: string }>) => {
  return instance.post<ResponseData<PageResult<OrderManageType>>>('/order/listForAdmin', params)
}
//删除订单（软删除）
export const deleteOrderAPI = (id: string) => {
  return instance.delete(`/order/delete/${id}`)
}

//取消订单
export const cancelOrderAPI = (id: string) => {
  return instance.post('/order/cancel', { orderId: id })
}

//退款订单
export const refundOrderAPI = (id: string, reason: string) => {
  return instance.post('/order/refund', { orderId: id, reason })
}
//获取今日订单数据
export const getTodayOrderAPI = () => {
  return instance.get<ResponseData<{ orderNumber: number, CompletedOrders: number, total: number }>>('/order/today/orders')
}