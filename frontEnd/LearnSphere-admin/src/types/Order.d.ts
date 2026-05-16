//订单管理类型
export type OrderManageType = {
  id: string,
  orderNo: string,
  studentId: string,
  studentPhone: string,
  studentNickname: string,
  courseId: string,
  courseName: string,
  price: number,
  payWay: PayWayEnum,
  status: OrderStatusEnum,
  createTime: string,
  payTime?: string,
  refundTime?: string,
  refundReason?: string
}
export enum PayWayEnum {
  ALI_PAY = 0,
  WEIXIN_PAY = 1
}

export enum OrderStatusEnum {
  PENDING_PAY = "0",
  ALREADY_PAY = "1",
  ALREADY_CANCEL = "2",
  ALREADY_REFUND = "3"
}

