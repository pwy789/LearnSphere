import type { PageResult, ResponseData } from "@/types/Common"
import type { ConfirmOrder, CreateOrderOption, MyOrders } from "@/types/Order"
import instance from "@/utils/http"

//获取课程的基本信息和创建订单token凭证
export const getOrderTokenAPI=(courseId:string)=>{
  return instance.get<ResponseData<ConfirmOrder>>('/order/confirmOrder',{params:{courseId}})
}
//创建订单
export const createOrderAPI=(option:CreateOrderOption)=>{
   return instance.post<ResponseData<string>>('/order/create',option)
}
//查询我的订单
export const getMyOrderAPI=(option:{page:number,pageSize:number,condition:{status:number|undefined,startTime:string,endTime:string,orderNo:string}})=>{
  return instance.post<ResponseData<PageResult<MyOrders>>>(`/order/listForStudent`,option)
}
//逻辑批量删除订单数据
export const batchDeleteOrderAPI=(orderIds:string[])=>{
  return instance.delete<ResponseData<string>>('/order/batchDel',{data:{orderIds}})
}
//取消订单
export const cancelOrderAPI=(orderId:string)=>{
  return instance.post('/order/cancel',{orderId})
}
// 申请退款
export const refundOrderAPI=(orderRefund:{orderId:string,reason:string})=>{
  return instance.post<ResponseData<string>>('/order/refund',orderRefund)
}
//去支付
export const goPayAPI=(orderId:string)=>{
  return instance.post<ResponseData<string>>('/order/goPay',{orderId})
}