package com.pwy.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "wx.login")
@Getter
@Setter
public class WxLoginProperties {

    private String appId;

    private String secret;

    private String domain;

    private String redirectUri;
}
