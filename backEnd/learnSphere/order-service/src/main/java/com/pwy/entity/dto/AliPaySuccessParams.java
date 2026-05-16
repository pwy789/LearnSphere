package com.pwy.entity.dto;

import lombok.Data;

import java.math.BigDecimal;

//支付宝支付成功后阿里调用notify_url时携带的参数
@Data
public class AliPaySuccessParams {
    private String gmt_create; //交易创建时间

    private String gmt_payment; //订单支付时间

    private String sign; //签名

    private String out_trade_no; //订单号

    private BigDecimal total_amount; //交易金额

    private String passback_params; //支付宝回传参数,这里我前面将订单的业务主键id传递过来

    private String trade_status; //订单状态:交易成功,交易关闭...
}
