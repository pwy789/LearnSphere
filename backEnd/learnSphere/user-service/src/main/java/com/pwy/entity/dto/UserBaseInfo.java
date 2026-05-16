package com.pwy.entity.dto;

import lombok.Data;

import java.util.List;

//通过access_token拿到的微信用户的基本信息
@Data
public class UserBaseInfo {
    private String openid;

    private String nickname;

    private Short sex;

    private String headimgurl;

    private List<String> privilege;

    private String unionid;

    private String qrCodeId; //二维码唯一标识,返回给模板使用的

    private String redirect_url; //回调域名,返回给模板使用的

    private boolean isBindWxBusiness;

}
