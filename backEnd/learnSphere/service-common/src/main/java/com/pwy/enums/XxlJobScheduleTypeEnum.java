package com.pwy.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum XxlJobScheduleTypeEnum {

    FIX_RATE("固定速度","FIX_RATE"),
    NONE("无","NONE"),
    CRON("CRON","CRON");

    private final String name;

    private final String code;
}
