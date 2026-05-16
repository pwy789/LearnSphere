package com.pwy.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

//订单事件（实时订单）枚举
@AllArgsConstructor
@Getter
public enum OrderEventEnum {

    PAYMENT_COMPLETED("支付完成"),

    ORDER_GENERATION("订单生成"),

    ORDER_REFUND("订单退款"),

    CANCEL_ORDER("取消订单");

    private final String desc;


}
