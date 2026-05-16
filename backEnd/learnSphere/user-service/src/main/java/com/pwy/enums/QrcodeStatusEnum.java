package com.pwy.enums;

import lombok.Getter;

@Getter
public enum QrcodeStatusEnum {

    QRCODE_NEW("待扫描","0"),

    QRCODE_TO_BE_CONFIRM("待确认","1"),

    QRCODE_ALREADY_USED("已使用","2"),

    QRCODE_ALREADY_CANCEL("已取消","3"),

    QRCODE_ALREADY_EXPIRED("已过期","4");

    private final String name;

    private final String code;

    QrcodeStatusEnum(String name,String code){
        this.name=name;
        this.code=code;
    }

}
