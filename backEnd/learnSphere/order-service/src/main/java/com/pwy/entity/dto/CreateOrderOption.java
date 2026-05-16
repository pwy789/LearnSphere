package com.pwy.entity.dto;

import lombok.Data;
//创建订单参数
@Data
public class CreateOrderOption {

    private String courseId;

    private String payWay;

    private String identityToken;
}
