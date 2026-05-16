package com.pwy.entity.dto;

import lombok.Data;
//这个实体类接收微信返回的包含access_token,openid等相关信息
@Data
public class AccessTokenInfo {

    private String accessToken;

    private String expiresIn;

    private String refreshToken;

    private String openid;

    private String scope;

    private String isSnapshotuser;

    private String unionid;
}
