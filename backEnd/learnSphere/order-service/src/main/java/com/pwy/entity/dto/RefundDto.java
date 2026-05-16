package com.pwy.entity.dto;

import lombok.Data;
//申请退款参数
@Data
public class RefundDto {

    private String orderId;

    private String reason;
}
