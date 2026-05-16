package com.pwy.config;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConfig;
import com.alipay.api.DefaultAlipayClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class AliPayConfig {
    @Autowired
    private AlipayProperties alipayProperties;

    @Bean
    public AlipayClient alipayClient() throws AlipayApiException {
         AlipayConfig config=new AlipayConfig();
         config.setServerUrl(alipayProperties.getGateway_url());
         config.setAppId(alipayProperties.getAppid());
         config.setPrivateKey(alipayProperties.getApp_private_key());
         config.setFormat(alipayProperties.getFormat());
         config.setCharset(alipayProperties.getCharset());
         config.setAlipayPublicKey(alipayProperties.getAlipay_public_key());
         config.setSignType(alipayProperties.getSign_type());
         return new DefaultAlipayClient(config);
    }
}
