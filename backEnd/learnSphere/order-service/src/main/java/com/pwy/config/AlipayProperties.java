package com.pwy.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "alipay")
public class AlipayProperties {

    private String appid;

    private String app_public_key;

    private String app_private_key;

    private String alipay_public_key;

    private String protocol;

    private String format;

    private String charset;

    private String gateway_url;

    private String sign_type;

    private String notify_url;

    private String return_url;
}
