package com.pwy.config;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatMemoryConfig {
    @Value("${spring.ai.memory.redis.host}")
    private String redisHost;
    @Value("${spring.ai.memory.redis.port}")
    private int redisPort;
    @Value("${spring.ai.memory.redis.timeout}")
    private int timeout;


    //配置将会话存入mysql或者redis,形参中指定JdbcChatMemoryRepository或者RedisChatMemoryRepository
    @Bean
    public ChatMemory chatMemory(MyChatMemoryRepositoryImpl chatMemoryRepository){
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(20) //最多存储10轮对话
                .build();
    }
}
