package com.pwy.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WeChatRequestDto {

    private String signature;

    private String timestamp;

    private String nonce;

    private String echostr;
}
