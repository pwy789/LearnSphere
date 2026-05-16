package com.pwy.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

@Getter
@AllArgsConstructor
public enum PayWayEnum {
    ALI_PAY("支付宝支付","alipay",(short) 0),
    WEIXIN_PAY("微信支付","wxpay",(short) 1);

    private final String desc;

    private final String way;

    private final Short code;
    //判断枚举值是否合法
    public static boolean isPayWayLegal(String payWay){
        for (PayWayEnum enumItem : PayWayEnum.values()) {
            if(payWay.equals(enumItem.way)) return true;
        }
        return false;
    }
    //返回枚举的code值
    public static short getEnumCodeByWay(String way){
        for (PayWayEnum enumItem : PayWayEnum.values()) {
            if(enumItem.way.equals(way)) return enumItem.code;
        }
        return 0;
    }
    //根据code值获取desc
    public static String getDesc(Short code){
        for (PayWayEnum enumItem : PayWayEnum.values()) {
            if(Objects.equals(code, enumItem.getCode())) return enumItem.getDesc();
        }
        return null;
    }

}
