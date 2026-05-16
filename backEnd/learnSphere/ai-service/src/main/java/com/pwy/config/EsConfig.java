package com.pwy.config;



import org.apache.http.Header;
import org.apache.http.HttpHost;
import org.apache.http.message.BasicHeader;
import org.elasticsearch.client.RestClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Base64;

@Configuration
public class EsConfig {
    String username = "elastic";
    String password = "123321";

    // 生成Basic认证的编码字符串
    String credentials = username + ":" + password;
    String encodedCredentials = Base64.getEncoder().encodeToString(credentials.getBytes());
    @Bean
    public RestClient restClient(){
        return RestClient.builder(new HttpHost("localhost",9200))
                .setDefaultHeaders(new Header[]{
                        new BasicHeader("Authorization","Basic "+encodedCredentials)
                }).build();
    }
}
