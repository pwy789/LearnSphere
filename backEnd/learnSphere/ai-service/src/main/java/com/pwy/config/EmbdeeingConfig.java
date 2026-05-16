package com.pwy.config;

import org.springframework.boot.autoconfigure.web.client.RestClientBuilderConfigurer;
import org.springframework.boot.web.client.ClientHttpRequestFactories;
import org.springframework.boot.web.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.web.client.RestClient;
import java.time.Duration;

//@Configuration
public class EmbdeeingConfig {

    //配置一个简单的向量数据库,存储在内存中,测试学习使用
/*    @Bean
    public VectorStore vectorStore(OllamaEmbeddingModel embeddingModel){
        return  SimpleVectorStore.builder(embeddingModel).build();
    }*/
    //延长大模型响应超时时间
    @Bean
    @Scope("prototype")
    public RestClient.Builder restClientBuilder(RestClientBuilderConfigurer restClientBuilderConfigurer){
        RestClient.Builder builder=RestClient.builder()
                .requestFactory(ClientHttpRequestFactories.get(ClientHttpRequestFactorySettings.DEFAULTS
                        .withConnectTimeout(Duration.ofSeconds(60)
                        ).withReadTimeout(Duration.ofSeconds(60))));
        return restClientBuilderConfigurer.configure(builder);
    }
}
