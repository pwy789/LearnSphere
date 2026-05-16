package com.pwy.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

//订单状态枚举
@Getter
@AllArgsConstructor
public enum OrderStatusEnum {
    PENDING_PAY("待支付",(short)0),

    ALREADY_PAY("已支付",(short)1),

    ALREADY_CANCEL("已取消",(short)2),

    ALREADY_REFUND("已退款",(short)3);

    private final String name;

    private final Short code;

   public static boolean checkLegal(short code){
       for (OrderStatusEnum value : OrderStatusEnum.values()) {
           if(code==value.getCode()) return true;
       }
       return false;
    }
    //根据code获得name
   public static String getName(Short code){
       for (OrderStatusEnum value : OrderStatusEnum.values()) {
           if(Objects.equals(code, value.getCode())) return value.getName();
       }
       return null;
   }
}
