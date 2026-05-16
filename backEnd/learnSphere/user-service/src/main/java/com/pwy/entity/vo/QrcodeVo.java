package com.pwy.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//返回二维码的base64值以及其唯一标识给前端
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QrcodeVo {
    private String qrcodeBase64;

    private String qrcodeId;
}
