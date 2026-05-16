package com.pwy.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NoteFormatEnum {
    TXT("文本格式","txt"),
    MARKDOWN("markdown格式","markdown");

    private final String name;
    @EnumValue
    @JsonValue
    private final String value;
}
