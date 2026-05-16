package com.pwy.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//双token映射
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoubleToken {

    private String accessToken;

    private String refreshToken;
}
