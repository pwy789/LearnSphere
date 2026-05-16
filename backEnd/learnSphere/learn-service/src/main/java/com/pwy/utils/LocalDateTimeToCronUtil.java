package com.pwy.utils;

import java.time.LocalDateTime;

public class LocalDateTimeToCronUtil {

    public static String convert(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new IllegalArgumentException("LocalDateTime cannot be null");
        }

        // 秒
        int second = dateTime.getSecond();
        // 分
        int minute = dateTime.getMinute();
        // 时
        int hour = dateTime.getHour();
        // 日
        int dayOfMonth = dateTime.getDayOfMonth();
        // 月
        int month = dateTime.getMonthValue();
        // 周（使用?表示不指定，因为已指定日）
        String dayOfWeek = "?";
        // 年（留空表示不限制）
        int year = dateTime.getYear();

        // 构建Cron表达式
        return String.format("%d %d %d %d %d %s %s",
                second, minute, hour, dayOfMonth, month, dayOfWeek, year).trim();
    }


}