//确认订单页面展示的课程信息以及订单生成token凭证
export type ConfirmOrder={
  courseInfo:{
    id:string,
    name:string,
    coverUrl:string,
    price:number,
    teacherName:string,
    school:string
  },
  identityToken:string,
  total:number
}
//创建订单参数
export type CreateOrderOption={
  payWay:'alipay'|'wxpay', //支付方式
  courseId:string, //课程id
  identityToken:string //订单创建凭证
}

//我的订单类型
export type MyOrders={
  id:string,
  courseName:string,
  price:number,
  payWay:number,
  payTime:string,
  status:number,
  createTime:string,
  orderNo:string,
  isChecked:boolean
} 